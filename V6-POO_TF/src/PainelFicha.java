import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

// Área da direita da janela principal: a ficha EDITÁVEL do personagem selecionado.
//   Coluna esquerda: retrato/foto, vida, mana, exportação e (no canto inferior) as fórmulas.
//   Direita: aba "Ficha" (identidade, atributos e ações) e aba "Inventário".
public class PainelFicha extends JPanel {

    private Fichario fichario;
    private Runnable aoAlterar;   // avisa a janela principal para atualizar a lista
    private Personagem personagem;
    private String abaAtual = "ficha";
    private boolean reconstruindo; // evita salvar o nome enquanto a tela é refeita

    public PainelFicha(Fichario fichario, Runnable aoAlterar) {
        super(new BorderLayout(20, 0));
        this.fichario = fichario;
        this.aoAlterar = aoAlterar;
        setBackground(Tema.FUNDO);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        mostrar(null);
    }

    public void mostrar(Personagem p) {
        reconstruindo = true;
        personagem = p;
        removeAll();
        if (p == null) {
            JLabel vazio = Tema.rotulo("Selecione ou cadastre um personagem", Tema.SUBTITULO, Tema.TEXTO_SUAVE);
            vazio.setHorizontalAlignment(SwingConstants.CENTER);
            add(vazio, BorderLayout.CENTER);
        } else {
            add(criarColunaEsquerda(p), BorderLayout.WEST);
            add(criarAreaAbas(p), BorderLayout.CENTER);
        }
        revalidate();
        repaint();
        reconstruindo = false;
    }

    // Executa uma edição; se o valor for inválido, mostra o aviso e desfaz na tela
    private void editar(Runnable alteracao) {
        try {
            alteracao.run();
            aoAlterar.run();
        } catch (NivelInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Nível inválido", JOptionPane.WARNING_MESSAGE);
            mostrar(personagem);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Valor inválido", JOptionPane.WARNING_MESSAGE);
            mostrar(personagem);
        }
    }

    // ---------- Coluna da esquerda ----------

    private JComponent criarColunaEsquerda(Personagem p) {
        JPanel coluna = new PainelRolavel();
        coluna.setBorder(new EmptyBorder(0, 0, 0, 6));

        Retrato retrato = new Retrato();
        retrato.setPersonagem(p);
        retrato.setPreferredSize(new Dimension(270, 250));
        retrato.setToolTipText("Clique para escolher uma foto");
        retrato.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                escolherFoto(p);
            }
        });

        BotaoTema alterarFoto = botaoPequeno(p.temFoto() ? "Trocar foto" : "Adicionar foto", BotaoTema.Estilo.SECUNDARIO);
        alterarFoto.addActionListener(e -> escolherFoto(p));
        BotaoTema removerFoto = botaoPequeno("Remover foto", BotaoTema.Estilo.SECUNDARIO);
        removerFoto.setEnabled(p.temFoto());
        removerFoto.addActionListener(e -> editar(() -> p.setFoto("")));
        JPanel botoesFoto = new JPanel(new GridLayout(1, 2, 8, 0));
        botoesFoto.setOpaque(false);
        botoesFoto.add(alterarFoto);
        botoesFoto.add(removerFoto);

        ControleRecurso vida = new ControleRecurso("Pontos de vida (PV)", Tema.VIDA, 1, delta -> {
            p.ajustarVida(delta);
            mostrar(p);
        });
        vida.setValores(p.getVidaAtual(), p.getVidaMaxima());

        ControleRecurso mana = new ControleRecurso("Mana", Tema.MANA, 1, delta -> {
            p.ajustarMana(delta);
            mostrar(p);
        });
        mana.setValores(p.getManaAtual(), p.getManaMaxima());

        BotaoTema pdf = new BotaoTema("Imprimir / PDF", BotaoTema.Estilo.PRIMARIO);
        pdf.addActionListener(e -> ImpressaoFicha.imprimir(this, p));
        BotaoTema docx = new BotaoTema("Word / Docs");
        docx.addActionListener(e -> exportarDocx(p));
        JPanel exportar = new JPanel(new GridLayout(1, 2, 8, 0));
        exportar.setOpaque(false);
        exportar.add(pdf);
        exportar.add(docx);
        BotaoTema remover = new BotaoTema("Remover personagem", BotaoTema.Estilo.PERIGO);
        remover.addActionListener(e -> remover(p));

        adicionarTravado(coluna, retrato);
        coluna.add(Box.createVerticalStrut(8));
        adicionarTravado(coluna, botoesFoto);
        coluna.add(Box.createVerticalStrut(14));
        adicionarTravado(coluna, vida);
        coluna.add(Box.createVerticalStrut(10));
        adicionarTravado(coluna, mana);
        coluna.add(Box.createVerticalStrut(16));
        adicionarTravado(coluna, exportar);
        coluna.add(Box.createVerticalStrut(8));
        adicionarTravado(coluna, remover);
        coluna.add(Box.createVerticalStrut(16));
        coluna.add(Box.createVerticalGlue()); // empurra as fórmulas para o canto inferior
        adicionarTravado(coluna, criarCartaoFormulas(p));

        JComponent rolagem = Tema.rolagem(coluna);
        rolagem.setPreferredSize(new Dimension(290, 10));
        return rolagem;
    }

    // Cartão do canto inferior esquerdo com as contas de PV, Mana e inventário
    private PainelCartao criarCartaoFormulas(Personagem p) {
        PainelCartao cartao = new PainelCartao(Tema.SUPERFICIE);
        cartao.setBorder(new EmptyBorder(12, 14, 12, 14));
        cartao.add(Tema.legenda("Como os valores são calculados"), BorderLayout.NORTH);

        int niveis = p.getNivel() - 1;
        JPanel linhas = new JPanel(new GridLayout(0, 1, 0, 4));
        linhas.setOpaque(false);
        linhas.add(linhaFormula("PV", Tema.VIDA, p.getVidaInicial() + " + " + p.getForca() + " FOR + "
                + p.getVidaPorNivel() + "×" + niveis + " = " + p.getVidaMaxima()));
        linhas.add(linhaFormula("Mana", new Color(120, 150, 255), p.getManaInicial() + " + " + p.getInteligencia()
                + " INT + " + p.getManaPorNivel() + "×" + niveis + " = " + p.getManaMaxima()));
        linhas.add(linhaFormula("Itens", Tema.OURO, Personagem.CAPACIDADE_BASE + " + " + p.getForca()
                + " FOR = " + p.getCapacidadeInventario() + " espaços"));
        linhas.add(Tema.rotulo("<html>" + p.getTipo() + ": +" + p.getVidaPorNivel() + " PV e +"
                + p.getManaPorNivel() + " Mana por nível (" + niveis + " acima do 1º).</html>",
                Tema.PEQUENA, Tema.TEXTO_SUAVE));
        cartao.setConteudo(linhas);
        return cartao;
    }

    private JPanel linhaFormula(String nome, Color cor, String conta) {
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        JLabel rotulo = Tema.rotulo(nome, Tema.NEGRITO, cor);
        rotulo.setPreferredSize(new Dimension(42, 18));
        linha.add(rotulo, BorderLayout.WEST);
        linha.add(Tema.rotulo(conta, Tema.NORMAL, Tema.TEXTO), BorderLayout.CENTER);
        return linha;
    }

    // ---------- Área da direita: abas ----------

    private JComponent criarAreaAbas(Personagem p) {
        CardLayout cartas = new CardLayout();
        JPanel conteudo = new JPanel(cartas);
        conteudo.setOpaque(false);
        conteudo.add(Tema.rolagem(criarAbaFicha(p)), "ficha");
        conteudo.add(Tema.rolagem(criarAbaInventario(p)), "inventario");

        String[] chaves = {"ficha", "inventario"};
        String[] titulos = {"Ficha e ações", "Inventário (" + p.getInventario().getQuantidadeItens() + ")"};
        BotaoAba[] abas = new BotaoAba[chaves.length];
        JPanel linhaAbas = new JPanel(new GridLayout(1, chaves.length));
        linhaAbas.setOpaque(false);
        for (int i = 0; i < chaves.length; i++) {
            abas[i] = new BotaoAba(titulos[i]);
            final String chave = chaves[i];
            abas[i].addActionListener(e -> {
                abaAtual = chave;
                cartas.show(conteudo, chave);
                for (int j = 0; j < abas.length; j++) {
                    abas[j].setSelecionada(chaves[j].equals(chave));
                }
            });
            abas[i].setSelecionada(chaves[i].equals(abaAtual));
            linhaAbas.add(abas[i]);
        }
        cartas.show(conteudo, abaAtual);

        PainelCartao cabecalho = new PainelCartao();
        cabecalho.setBorder(new EmptyBorder(1, 1, 1, 1));
        cabecalho.setConteudo(linhaAbas);

        JPanel area = new JPanel(new BorderLayout(0, 16));
        area.setOpaque(false);
        area.add(cabecalho, BorderLayout.NORTH);
        area.add(conteudo, BorderLayout.CENTER);
        return area;
    }

    // Aba "Ficha e ações": identidade, atributos e ações na mesma tela
    private JPanel criarAbaFicha(Personagem p) {
        JPanel aba = colunaVertical();
        Color cor = Tema.corDaClasse(p.getTipo());

        // Identidade
        adicionarTravado(aba, new Faixa("Identidade"));
        aba.add(Box.createVerticalStrut(12));

        JTextField campoNome = new JTextField(p.getNome());
        Tema.estilizarCampo(campoNome);
        campoNome.setToolTipText("Digite o nome e tecle Enter");
        campoNome.addActionListener(e -> salvarNome(p, campoNome));
        campoNome.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                salvarNome(p, campoNome);
            }
        });

        JComboBox<Raca> comboRaca = new JComboBox<>(Raca.values());
        comboRaca.setSelectedItem(p.getRaca());
        Tema.estilizarCampo(comboRaca);
        comboRaca.addActionListener(e -> {
            if (!reconstruindo && comboRaca.getSelectedItem() != p.getRaca()) {
                editar(() -> p.setRaca((Raca) comboRaca.getSelectedItem()));
            }
        });

        // Nível: o "+" fica desativado no nível máximo (20).
        // Se o jogador DIGITAR um valor acima de 20, a NivelInvalidoException mostra o aviso.
        SeletorNumero nivel = new SeletorNumero(p.getNivel(), 1, Personagem.NIVEL_MAXIMO, SeletorNumero.Modo.DIGITAVEL,
                novo -> editar(() -> p.setNivel(novo)));
        nivel.setToolTipText("Nível de 1 a " + Personagem.NIVEL_MAXIMO + " (digite e tecle Enter)");

        JPanel identidade = new JPanel(new GridLayout(2, 4, 12, 6));
        identidade.setOpaque(false);
        identidade.add(Tema.legenda("Nome"));
        identidade.add(Tema.legenda("Classe"));
        identidade.add(Tema.legenda("Raça"));
        identidade.add(Tema.legenda("Nível (máx. " + Personagem.NIVEL_MAXIMO + ")"));
        identidade.add(campoNome);
        identidade.add(Tema.rotulo(p.getTipo(), Tema.SUBTITULO, cor));
        identidade.add(comboRaca);
        identidade.add(nivel);
        adicionarTravado(aba, identidade);
        aba.add(Box.createVerticalStrut(20));

        // Atributos
        adicionarTravado(aba, new Faixa("Atributos"));
        aba.add(Box.createVerticalStrut(12));
        JPanel atributos = new JPanel(new GridLayout(1, 4, 12, 0));
        atributos.setOpaque(false);
        atributos.add(cartaoAtributo("Força", p.getForca(), cor, v -> editar(() -> p.setForca(v))));
        atributos.add(cartaoAtributo("Inteligência", p.getInteligencia(), cor, v -> editar(() -> p.setInteligencia(v))));
        atributos.add(cartaoAtributo("Defesa", p.getDefesa(), cor, v -> editar(() -> p.setDefesa(v))));
        atributos.add(cartaoAtributo("Destreza", p.getDestreza(), cor, v -> editar(() -> p.setDestreza(v))));
        adicionarTravado(aba, atributos);
        aba.add(Box.createVerticalStrut(20));

        // Ações
        adicionarAcoes(aba, p, cor);
        aba.add(Box.createVerticalGlue());
        return aba;
    }

    private void adicionarAcoes(JPanel aba, Personagem p, Color cor) {
        List<Acao> acoes = p.getAcoes();
        adicionarTravado(aba, new Faixa("Ações"));
        aba.add(Box.createVerticalStrut(12));

        if (acoes.isEmpty()) {
            adicionarTravado(aba, Tema.rotulo("Nenhuma ação cadastrada. Crie a primeira abaixo.",
                    Tema.NORMAL, Tema.TEXTO_SUAVE));
            aba.add(Box.createVerticalStrut(12));
        } else {
            JPanel colunas = linhaAcao(Tema.legenda("Ação"), Tema.legenda("Dano"),
                    Tema.legenda("Custo"), new JLabel());
            colunas.setBorder(new EmptyBorder(0, 16, 2, 12));
            adicionarTravado(aba, colunas);
        }

        for (Acao a : acoes) {
            PainelCartao cartao = new PainelCartao();
            cartao.setBorder(new EmptyBorder(12, 16, 12, 12));

            BotaoTema editarBotao = botaoPequeno("Editar", BotaoTema.Estilo.SECUNDARIO);
            editarBotao.addActionListener(e -> abrirEditorAcao(p, a));
            BotaoTema removerBotao = botaoPequeno("Remover", BotaoTema.Estilo.PERIGO);
            removerBotao.addActionListener(e -> {
                p.removerAcao(a);
                aoAlterar.run();
            });
            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            botoes.setOpaque(false);
            botoes.add(editarBotao);
            botoes.add(removerBotao);

            JLabel custo = Tema.rotulo(a.getCustoMana() == 0 ? "Grátis" : a.getCustoMana() + " mana",
                    Tema.NEGRITO, a.getCustoMana() == 0 ? Tema.SUCESSO : new Color(120, 150, 255));
            cartao.add(linhaAcao(Tema.rotulo(a.getNome().toUpperCase(), Tema.NEGRITO, cor),
                    Tema.rotulo(a.getDano(), Tema.NEGRITO, Tema.TEXTO), custo, botoes), BorderLayout.NORTH);
            if (!a.getDescricao().isEmpty()) {
                cartao.setConteudo(textoDescricao(a.getDescricao()));
            }
            adicionarTravado(aba, cartao);
            aba.add(Box.createVerticalStrut(8));
        }

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setBorder(new EmptyBorder(6, 0, 0, 0));
        rodape.add(Tema.rotulo(acoes.size() + " de " + Personagem.MAXIMO_ACOES + " ações",
                Tema.NEGRITO, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        BotaoTema nova = new BotaoTema("+ Nova ação", BotaoTema.Estilo.PRIMARIO);
        nova.setEnabled(acoes.size() < Personagem.MAXIMO_ACOES);
        nova.addActionListener(e -> abrirEditorAcao(p, null));
        rodape.add(nova, BorderLayout.EAST);
        adicionarTravado(aba, rodape);
    }

    // Aba "Inventário"
    private JPanel criarAbaInventario(Personagem p) {
        JPanel aba = colunaVertical();
        Inventario inv = p.getInventario();

        adicionarTravado(aba, new Faixa("Inventário"));
        aba.add(Box.createVerticalStrut(14));

        JPanel capacidade = new JPanel(new BorderLayout(0, 6));
        capacidade.setOpaque(false);
        capacidade.add(Tema.legenda("Capacidade"), BorderLayout.NORTH);
        BarraRecurso barra = new BarraRecurso(Tema.OURO);
        barra.setValores(inv.getQuantidadeItens(), p.getCapacidadeInventario());
        barra.setTexto(inv.getQuantidadeItens() + " de " + p.getCapacidadeInventario() + " espaços  ·  "
                + Personagem.CAPACIDADE_BASE + " (base) + " + p.getForca() + " (FOR)");
        barra.setPreferredSize(new Dimension(200, 28));
        barra.setCor(Tema.OURO.darker());
        capacidade.add(barra, BorderLayout.CENTER);
        adicionarTravado(aba, capacidade);
        aba.add(Box.createVerticalStrut(16));

        List<Item> itens = inv.getItens();
        if (itens.isEmpty()) {
            adicionarTravado(aba, Tema.rotulo("Nenhum item na mochila.", Tema.NORMAL, Tema.TEXTO_SUAVE));
            aba.add(Box.createVerticalStrut(12));
        }
        for (Item item : itens) {
            PainelCartao cartao = new PainelCartao();
            cartao.setBorder(new EmptyBorder(10, 16, 10, 12));
            JPanel topo = new JPanel(new BorderLayout(12, 0));
            topo.setOpaque(false);
            topo.add(Tema.rotulo(item.getNome(), Tema.NEGRITO, Tema.TEXTO), BorderLayout.CENTER);
            JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            direita.setOpaque(false);
            direita.add(Tema.rotulo(item.getValor() + " moedas", Tema.NEGRITO, Tema.OURO));
            BotaoTema editarItem = botaoPequeno("Editar", BotaoTema.Estilo.SECUNDARIO);
            editarItem.addActionListener(e -> abrirEditorItem(p, item));
            BotaoTema removerItem = botaoPequeno("Remover", BotaoTema.Estilo.PERIGO);
            removerItem.addActionListener(e -> {
                inv.removerItem(item);
                aoAlterar.run();
            });
            direita.add(editarItem);
            direita.add(removerItem);
            topo.add(direita, BorderLayout.EAST);
            cartao.add(topo, BorderLayout.NORTH);
            if (!item.getDescricao().isEmpty()) {
                cartao.setConteudo(textoDescricao(item.getDescricao()));
            }
            adicionarTravado(aba, cartao);
            aba.add(Box.createVerticalStrut(8));
        }

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(Tema.rotulo("Valor total: " + inv.getValorTotal() + " moedas", Tema.SUBTITULO, Tema.OURO),
                BorderLayout.WEST);
        BotaoTema adicionar = new BotaoTema("+ Adicionar item", BotaoTema.Estilo.PRIMARIO);
        adicionar.setEnabled(p.getEspacosLivres() > 0);
        adicionar.addActionListener(e -> abrirEditorItem(p, null));
        rodape.add(adicionar, BorderLayout.EAST);
        rodape.setBorder(new EmptyBorder(8, 0, 0, 0));
        adicionarTravado(aba, rodape);
        aba.add(Box.createVerticalGlue());
        return aba;
    }

    // ---------- Ações dos botões ----------

    private void salvarNome(Personagem p, JTextField campo) {
        if (reconstruindo || campo.getText().trim().equals(p.getNome())) {
            return;
        }
        try {
            fichario.renomear(p, campo.getText());
            aoAlterar.run();
        } catch (IllegalArgumentException ex) {
            campo.setText(p.getNome());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Nome inválido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void escolherFoto(Personagem p) {
        File arquivo = escolherImagem(this);
        if (arquivo == null) {
            return;
        }
        try {
            String caminho = Fotos.importar(arquivo);
            p.setFoto(caminho);
            aoAlterar.run();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Foto inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Abre o seletor de imagens; devolve null se o jogador cancelar
    public static File escolherImagem(java.awt.Component pai) {
        JFileChooser escolha = new JFileChooser();
        escolha.setDialogTitle("Escolher foto do personagem");
        escolha.setFileFilter(new FileNameExtensionFilter("Imagens (PNG, JPG, GIF, BMP)",
                "png", "jpg", "jpeg", "gif", "bmp"));
        if (escolha.showOpenDialog(pai) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return escolha.getSelectedFile();
    }

    private void abrirEditorAcao(Personagem p, Acao acao) {
        JanelaAcao janela = new JanelaAcao(this, p, acao);
        janela.setVisible(true);
        if (janela.foiSalvo()) {
            abaAtual = "ficha";
            aoAlterar.run();
        }
    }

    private void abrirEditorItem(Personagem p, Item item) {
        JanelaItem janela = new JanelaItem(this, p, item);
        janela.setVisible(true);
        if (janela.foiSalvo()) {
            abaAtual = "inventario";
            aoAlterar.run();
        }
    }

    private void exportarDocx(Personagem p) {
        JFileChooser escolha = new JFileChooser();
        escolha.setDialogTitle("Exportar ficha para Word / Google Docs");
        escolha.setFileFilter(new FileNameExtensionFilter("Documento do Word (*.docx)", "docx"));
        escolha.setSelectedFile(new File("Ficha - " + p.getNome() + ".docx"));
        if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arquivo = escolha.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".docx")) {
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".docx");
        }
        try {
            ExportadorDocx.exportar(p, arquivo);
            JOptionPane.showMessageDialog(this, "Ficha exportada para:\n" + arquivo.getAbsolutePath()
                    + "\n\nAbra no Word, ou envie ao Google Drive e abra com o Google Docs.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao exportar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remover(Personagem p) {
        int resposta = JOptionPane.showConfirmDialog(this, "Remover " + p.getNome() + " do fichário?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            fichario.remover(p);
            aoAlterar.run();
        }
    }

    // ---------- Auxiliares de layout ----------

    private JPanel colunaVertical() {
        JPanel p = new PainelRolavel();
        p.setBorder(new EmptyBorder(0, 0, 0, 8));
        return p;
    }

    private void adicionarTravado(JPanel destino, JComponent c) {
        Tema.travarAltura(c);
        destino.add(c);
    }

    private BotaoTema botaoPequeno(String texto, BotaoTema.Estilo estilo) {
        BotaoTema b = new BotaoTema(texto, estilo);
        b.setBorder(new EmptyBorder(5, 10, 5, 10));
        return b;
    }

    private JLabel textoDescricao(String texto) {
        JLabel descricao = new JLabel("<html><body style='width:420px'>" + escaparHtml(texto) + "</body></html>");
        descricao.setFont(Tema.NORMAL);
        descricao.setForeground(Tema.TEXTO_SUAVE);
        return descricao;
    }

    private PainelCartao cartaoAtributo(String nome, int valor, Color cor, IntConsumer aoMudar) {
        PainelCartao cartao = new PainelCartao();
        JLabel titulo = Tema.legenda(nome);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        cartao.add(titulo, BorderLayout.NORTH);
        JPanel centro = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        centro.setOpaque(false);
        centro.add(new SeloHexagonal(String.valueOf(valor), cor, 64));
        cartao.setConteudo(centro);
        cartao.add(new SeletorNumero(valor, Personagem.ATRIBUTO_MINIMO, Personagem.ATRIBUTO_MAXIMO,
                SeletorNumero.Modo.SO_BOTOES, aoMudar), BorderLayout.SOUTH);
        return cartao;
    }

    // Colunas: nome | dano | custo | botões
    private JPanel linhaAcao(JComponent nome, JComponent dano, JComponent custo, JComponent botoes) {
        JPanel linha = new JPanel(new BorderLayout(12, 0));
        linha.setOpaque(false);
        nome.setPreferredSize(new Dimension(170, nome.getPreferredSize().height));
        custo.setPreferredSize(new Dimension(70, custo.getPreferredSize().height));
        botoes.setPreferredSize(new Dimension(160, Math.max(28, botoes.getPreferredSize().height)));
        JPanel direita = new JPanel(new BorderLayout(12, 0));
        direita.setOpaque(false);
        direita.add(custo, BorderLayout.WEST);
        direita.add(botoes, BorderLayout.EAST);
        linha.add(nome, BorderLayout.WEST);
        linha.add(dano, BorderLayout.CENTER);
        linha.add(direita, BorderLayout.EAST);
        return linha;
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
