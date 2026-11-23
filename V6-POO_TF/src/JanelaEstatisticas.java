import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// Janela auxiliar: painel de estatísticas do grupo (requisito 8d do enunciado).
//   i.   número total de personagens e número por tipo de especialização (classe)
//   ii.  somatórios de atributos numéricos (PV, Mana, valor dos itens)
//   iii. médias de atributos numéricos (nível, Força)
// Todos os números vêm do Fichario, que calcula com streams.
public class JanelaEstatisticas extends JDialog {

    public JanelaEstatisticas(JFrame dona, Fichario fichario) {
        super(dona, "Estatísticas do grupo", true);

        JPanel corpo = new PainelRolavel();
        corpo.setBorder(new EmptyBorder(24, 24, 24, 24));

        adicionar(corpo, Tema.rotulo("Estatísticas do grupo", Tema.TITULO, Tema.TEXTO), 4);
        adicionar(corpo, Tema.rotulo("Números calculados a partir de todos os personagens do fichário.",
                Tema.NORMAL, Tema.TEXTO_SUAVE), 20);

        // i, ii e iii em destaque
        JPanel blocos = new JPanel(new GridLayout(2, 3, 12, 12));
        blocos.setOpaque(false);
        blocos.add(bloco("Total de personagens", String.valueOf(fichario.contarTotal()), Tema.TEXTO));
        blocos.add(bloco("Soma do PV máximo", String.valueOf(fichario.somarVidaMaxima()), new Color(240, 110, 120)));
        blocos.add(bloco("Soma da Mana máxima", String.valueOf(fichario.somarManaMaxima()), new Color(120, 150, 255)));
        blocos.add(bloco("Nível médio", String.format("%.1f", fichario.mediaNivel()), Tema.TEXTO));
        blocos.add(bloco("Força média", String.format("%.1f", fichario.mediaForca()), Tema.TEXTO));
        blocos.add(bloco("Valor total em itens", fichario.somarValorInventarios() + " moedas", Tema.OURO));
        adicionar(corpo, blocos, 22);

        // i. Quantidade por tipo de especialização
        int total = Math.max(1, fichario.contarTotal()); // evita divisão por zero na barra
        JPanel porClasse = listaBarras();
        for (String tipo : Fichario.TIPOS) {
            long quantidade = fichario.contarPorTipo(tipo);
            porClasse.add(linhaBarra(tipo, (int) quantidade, total, String.valueOf(quantidade),
                    Tema.corDaClasse(tipo)));
        }
        JPanel porRaca = listaBarras();
        for (Raca raca : Raca.values()) {
            long quantidade = fichario.contarPorRaca(raca);
            porRaca.add(linhaBarra(raca.toString(), (int) quantidade, total, String.valueOf(quantidade), Tema.OURO));
        }
        JPanel distribuicao = new JPanel(new GridLayout(1, 2, 16, 0));
        distribuicao.setOpaque(false);
        distribuicao.add(cartao("Por classe (especialização)", porClasse));
        distribuicao.add(cartao("Por raça", porRaca));
        adicionar(corpo, new Faixa("Quantidade por tipo"), 12);
        adicionar(corpo, distribuicao, 22);

        // Ranking dos maiores PV (complementa a soma e a média)
        List<Personagem> ranking = fichario.rankingVida(5);
        int maior = ranking.isEmpty() ? 1 : ranking.get(0).getVidaMaxima();
        JPanel linhasRanking = listaBarras();
        for (int i = 0; i < ranking.size(); i++) {
            Personagem p = ranking.get(i);
            linhasRanking.add(linhaBarra((i + 1) + ". " + p.getNome(), p.getVidaMaxima(), maior,
                    p.getVidaMaxima() + " PV", Tema.corDaClasse(p.getTipo())));
        }
        adicionar(corpo, new Faixa("Maiores PV"), 12);
        adicionar(corpo, cartao(null, linhasRanking), 20);

        BotaoTema fechar = new BotaoTema("Fechar", BotaoTema.Estilo.PRIMARIO);
        fechar.addActionListener(e -> dispose());
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(fechar, BorderLayout.EAST);
        adicionar(corpo, rodape, 0);
        corpo.add(Box.createVerticalGlue());

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FUNDO);
        raiz.add(Tema.rolagem(corpo), BorderLayout.CENTER);
        setContentPane(raiz);
        setSize(880, 760);
        setLocationRelativeTo(dona);
    }

    // ---------- Auxiliares de layout ----------

    private void adicionar(JPanel destino, JComponent c, int espacoDepois) {
        Tema.travarAltura(c);
        destino.add(c);
        if (espacoDepois > 0) {
            destino.add(Box.createVerticalStrut(espacoDepois));
        }
    }

    // Cartão com um número grande e sua legenda
    private PainelCartao bloco(String nome, String valor, Color cor) {
        PainelCartao c = new PainelCartao();
        c.add(Tema.legenda(nome), BorderLayout.NORTH);
        c.setConteudo(Tema.rotulo(valor, Tema.TITULO, cor));
        return c;
    }

    private PainelCartao cartao(String titulo, JComponent conteudo) {
        PainelCartao c = new PainelCartao();
        if (titulo != null) {
            c.add(Tema.legenda(titulo), BorderLayout.NORTH);
        }
        c.setConteudo(conteudo);
        return c;
    }

    private JPanel listaBarras() {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 8));
        p.setOpaque(false);
        return p;
    }

    // Uma linha "nome  [barra proporcional]"
    private JPanel linhaBarra(String nome, int valor, int maximo, String texto, Color cor) {
        JPanel linha = new JPanel(new BorderLayout(12, 0));
        linha.setOpaque(false);
        JLabel rotulo = Tema.rotulo(nome, Tema.NEGRITO, Tema.TEXTO);
        rotulo.setPreferredSize(new Dimension(130, 22));
        BarraRecurso barra = new BarraRecurso(cor);
        barra.setPreferredSize(new Dimension(100, 22));
        barra.setValores(valor, maximo);
        barra.setTexto(texto);
        barra.setFont(Tema.PEQUENA);
        linha.add(rotulo, BorderLayout.WEST);
        linha.add(barra, BorderLayout.CENTER);
        return linha;
    }
}
