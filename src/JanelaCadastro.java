import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// Janela auxiliar de cadastro: o jogador escolhe classe, raça, nível e atributos,
// e vê ao lado o PV e a Mana calculados.
public class JanelaCadastro extends JDialog {

    private static final String[] SIGLAS = {"FOR", "INT", "DEF", "DES"};

    private Fichario fichario;
    private Personagem criado;

    private JTextField campoNome;
    private JComboBox<String> comboTipo;
    private JComboBox<Raca> comboRaca;
    private JSpinner spinnerNivel;
    private String foto = "";      // foto escolhida (caminho dentro da pasta fotos)
    private BotaoTema botaoFoto;
    private JLabel avisoNivel;
    private JSpinner[] spinnersAtributos;

    // Prévia
    private Avatar avatar;
    private JLabel previaNome;
    private JLabel previaDetalhe;
    private BarraRecurso previaVida;
    private BarraRecurso previaMana;
    private JLabel formulaVida;
    private JLabel formulaMana;
    private SeloHexagonal[] selos;
    private JLabel previaAcoes;

    public JanelaCadastro(JFrame dona, Fichario fichario) {
        super(dona, "Novo personagem", true);
        this.fichario = fichario;

        JPanel raiz = new JPanel(new BorderLayout(20, 0));
        raiz.setBackground(Tema.FUNDO);
        raiz.setBorder(new EmptyBorder(24, 24, 24, 24));
        raiz.add(criarFormulario(), BorderLayout.CENTER);
        raiz.add(criarPrevia(), BorderLayout.EAST);
        setContentPane(raiz);

        atualizarPrevia();
        pack();
        setResizable(false);
        setLocationRelativeTo(dona);
    }

    // Personagem cadastrado (ou null se cancelou)
    public Personagem getCriado() {
        return criado;
    }

    private JComponent criarFormulario() {
        campoNome = new JTextField(18);
        comboTipo = new JComboBox<>(Fichario.TIPOS);
        comboRaca = new JComboBox<>(Raca.values());
        spinnerNivel = criarSpinner(1, 1, 99); // aceita digitar acima de 20 para mostrar o aviso
        Tema.estilizarCampo(campoNome);
        Tema.estilizarCampo(comboTipo);
        Tema.estilizarCampo(comboRaca);

        spinnersAtributos = new JSpinner[4];
        JPanel atributos = new JPanel(new GridLayout(2, 4, 10, 6));
        atributos.setOpaque(false);
        for (String sigla : SIGLAS) {
            atributos.add(Tema.legenda(sigla));
        }
        for (int i = 0; i < 4; i++) {
            spinnersAtributos[i] = criarSpinner(1, Personagem.ATRIBUTO_MINIMO, Personagem.ATRIBUTO_MAXIMO);
            atributos.add(spinnersAtributos[i]);
        }

        JPanel classeRaca = new JPanel(new GridLayout(2, 3, 10, 6));
        classeRaca.setOpaque(false);
        classeRaca.add(Tema.legenda("Classe"));
        classeRaca.add(Tema.legenda("Raça"));
        classeRaca.add(Tema.legenda("Nível (máx. " + Personagem.NIVEL_MAXIMO + ")"));
        classeRaca.add(comboTipo);
        classeRaca.add(comboRaca);
        classeRaca.add(spinnerNivel);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(380, 10));

        adicionar(form, Tema.rotulo("Novo personagem", Tema.TITULO, Tema.TEXTO), 2);
        adicionar(form, Tema.rotulo("Monte a ficha e confira os cálculos ao lado.", Tema.NORMAL, Tema.TEXTO_SUAVE), 20);
        adicionar(form, new Faixa("Identidade"), 12);
        adicionar(form, Tema.legenda("Nome"), 6);
        adicionar(form, campoNome, 12);
        adicionar(form, classeRaca, 4);
        avisoNivel = Tema.rotulo(" ", Tema.NEGRITO, new Color(240, 110, 120));
        adicionar(form, avisoNivel, 10);
        botaoFoto = new BotaoTema("Escolher foto do avatar...");
        botaoFoto.addActionListener(e -> escolherFoto());
        BotaoTema semFoto = new BotaoTema("Sem foto");
        semFoto.addActionListener(e -> {
            foto = "";
            botaoFoto.setText("Escolher foto do avatar...");
            atualizarPrevia();
        });
        JPanel linhaFoto = new JPanel(new BorderLayout(8, 0));
        linhaFoto.setOpaque(false);
        linhaFoto.add(botaoFoto, BorderLayout.CENTER);
        linhaFoto.add(semFoto, BorderLayout.EAST);
        adicionar(form, Tema.legenda("Foto (opcional)"), 6);
        adicionar(form, linhaFoto, 20);
        adicionar(form, new Faixa("Atributos"), 12);
        adicionar(form, atributos, 6);
        adicionar(form, Tema.rotulo("Valores de " + Personagem.ATRIBUTO_MINIMO + " a " + Personagem.ATRIBUTO_MAXIMO
                + ". Força soma no PV e Inteligência na Mana.", Tema.NORMAL, Tema.TEXTO_SUAVE), 24);

        BotaoTema cancelar = new BotaoTema("Cancelar");
        BotaoTema cadastrar = new BotaoTema("Cadastrar", BotaoTema.Estilo.PRIMARIO);
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(cadastrar);
        adicionar(form, botoes, 0);
        form.add(Box.createVerticalGlue());

        cancelar.addActionListener(e -> dispose());
        cadastrar.addActionListener(e -> cadastrar());
        campoNome.addActionListener(e -> cadastrar());
        comboTipo.addActionListener(e -> atualizarPrevia());
        comboRaca.addActionListener(e -> atualizarPrevia());
        campoNome.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarPrevia();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarPrevia();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarPrevia();
            }
        });
        return form;
    }

    private JSpinner criarSpinner(int valor, int minimo, int maximo) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(valor, minimo, maximo, 1));
        Tema.estilizarCampo(s);
        Tema.estilizarCampo(((JSpinner.DefaultEditor) s.getEditor()).getTextField());
        s.addChangeListener(e -> atualizarPrevia());
        return s;
    }

    private JComponent criarPrevia() {
        PainelCartao cartao = new PainelCartao();
        cartao.setPreferredSize(new Dimension(400, 600));
        cartao.setBorder(new EmptyBorder(20, 20, 20, 20));

        avatar = new Avatar(64);
        previaNome = Tema.rotulo(" ", Tema.TITULO, Tema.TEXTO);
        previaDetalhe = Tema.rotulo(" ", Tema.NEGRITO, Tema.TEXTO_SUAVE);
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(previaNome);
        textos.add(previaDetalhe);
        JPanel cabecalho = new JPanel(new BorderLayout(14, 0));
        cabecalho.setOpaque(false);
        cabecalho.add(avatar, BorderLayout.WEST);
        cabecalho.add(textos, BorderLayout.CENTER);

        previaVida = new BarraRecurso(Tema.VIDA);
        previaMana = new BarraRecurso(Tema.MANA);
        formulaVida = Tema.rotulo(" ", Tema.NORMAL, Tema.TEXTO_SUAVE);
        formulaMana = Tema.rotulo(" ", Tema.NORMAL, Tema.TEXTO_SUAVE);

        selos = new SeloHexagonal[4];
        JPanel atributos = new JPanel(new GridLayout(2, 4, 8, 4));
        atributos.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            selos[i] = new SeloHexagonal("0", Tema.DESTAQUE, 56);
            JPanel celula = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            celula.setOpaque(false);
            celula.add(selos[i]);
            atributos.add(celula);
        }
        for (String sigla : SIGLAS) {
            JLabel l = Tema.legenda(sigla);
            l.setHorizontalAlignment(JLabel.CENTER);
            atributos.add(l);
        }
        previaAcoes = Tema.rotulo(" ", Tema.NORMAL, Tema.TEXTO);

        JPanel corpo = new JPanel();
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        corpo.setOpaque(false);
        adicionar(corpo, Tema.legenda("Prévia da ficha"), 12);
        adicionar(corpo, cabecalho, 18);
        adicionar(corpo, Tema.legenda("Pontos de vida (PV)"), 4);
        adicionar(corpo, previaVida, 4);
        adicionar(corpo, formulaVida, 12);
        adicionar(corpo, Tema.legenda("Mana"), 4);
        adicionar(corpo, previaMana, 4);
        adicionar(corpo, formulaMana, 18);
        adicionar(corpo, atributos, 18);
        adicionar(corpo, Tema.legenda("Ações sugeridas (editáveis depois)"), 4);
        adicionar(corpo, previaAcoes, 0);
        cartao.setConteudo(corpo);
        return cartao;
    }

    private void adicionar(JPanel destino, JComponent c, int espacoDepois) {
        Tema.travarAltura(c);
        destino.add(c);
        if (espacoDepois > 0) {
            destino.add(Box.createVerticalStrut(espacoDepois));
        }
    }

    // Monta o personagem com os valores do formulário
    private void escolherFoto() {
        java.io.File arquivo = PainelFicha.escolherImagem(this);
        if (arquivo == null) {
            return;
        }
        try {
            foto = Fotos.importar(arquivo);
            botaoFoto.setText("Foto: " + arquivo.getName());
            atualizarPrevia();
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Foto inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Personagem montar(String nome) {
        Personagem p = Fichario.criarPersonagem((String) comboTipo.getSelectedItem(), nome,
                (Raca) comboRaca.getSelectedItem());
        p.setNivel((Integer) spinnerNivel.getValue());
        p.setForca((Integer) spinnersAtributos[0].getValue());
        p.setInteligencia((Integer) spinnersAtributos[1].getValue());
        p.setDefesa((Integer) spinnersAtributos[2].getValue());
        p.setDestreza((Integer) spinnersAtributos[3].getValue());
        p.setFoto(foto);
        return p;
    }

    private void atualizarPrevia() {
        if (selos == null) {
            return; // prévia ainda não foi criada
        }
        String nome = campoNome.getText().trim();
        Personagem p;
        try {
            p = montar(nome.length() >= Personagem.TAMANHO_MINIMO_NOME ? nome.replace(";", "") : "Herói");
            avisoNivel.setText(" ");
        } catch (NivelInvalidoException ex) {
            avisoNivel.setText(ex.getMessage());
            return; // mantém a prévia anterior até o nível voltar a ser válido
        }
        Color cor = Tema.corDaClasse(p.getTipo());
        avatar.setPersonagem(p);
        previaNome.setText(p.getNome());
        previaDetalhe.setText(p.getTipo() + " · " + p.getRaca() + " · Nível " + p.getNivel());
        previaVida.setValores(p.getVidaMaxima(), p.getVidaMaxima());
        previaMana.setValores(p.getManaMaxima(), p.getManaMaxima());
        formulaVida.setText(p.getFormulaVida());
        formulaMana.setText(p.getFormulaMana());
        int[] valores = {p.getForca(), p.getInteligencia(), p.getDefesa(), p.getDestreza()};
        for (int i = 0; i < 4; i++) {
            selos[i].setValor(String.valueOf(valores[i]));
            selos[i].setCor(cor);
        }
        StringBuilder acoes = new StringBuilder();
        for (Acao a : p.criarAcoesIniciais()) {
            if (acoes.length() > 0) {
                acoes.append("  ·  ");
            }
            acoes.append(a.getNome());
        }
        previaAcoes.setText(acoes.toString());
    }

    private void cadastrar() {
        try {
            Personagem p = montar(campoNome.getText());
            p.adicionarAcoesIniciais();
            fichario.adicionar(p);
            criado = p;
            dispose();
        } catch (NivelInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Nível inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }
}
