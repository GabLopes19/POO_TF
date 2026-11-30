import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

// Desenha a ficha em uma página A4 (fundo branco, pronta para imprimir).
// Para gerar PDF, o jogador escolhe "Microsoft Print to PDF" (Windows)
// ou "Salvar como PDF" (macOS/Linux) na janela de impressão.
public class ImpressaoFicha implements Printable {

    private static final Color TEXTO = new Color(30, 30, 40);
    private static final Color SUAVE = new Color(110, 110, 125);
    private static final Color LINHA = new Color(215, 215, 225);
    private static final Color FUNDO_CINZA = new Color(244, 244, 248);

    private Personagem personagem;

    public ImpressaoFicha(Personagem personagem) {
        this.personagem = personagem;
    }

    public static void imprimir(Component pai, Personagem p) {
        JOptionPane.showMessageDialog(pai,
                "Na próxima janela, escolha a impressora.\n"
                + "Para salvar em PDF, escolha \"Microsoft Print to PDF\" (Windows)\n"
                + "ou \"Salvar como PDF\" (macOS/Linux).",
                "Imprimir ficha", JOptionPane.INFORMATION_MESSAGE);
        PrinterJob trabalho = PrinterJob.getPrinterJob();
        trabalho.setJobName("Ficha - " + p.getNome());
        // Margens de 1,27 cm (36 pontos) para a ficha caber em uma página
        PageFormat formato = trabalho.defaultPage();
        Paper papel = formato.getPaper();
        papel.setImageableArea(36, 36, papel.getWidth() - 72, papel.getHeight() - 72);
        formato.setPaper(papel);
        trabalho.setPrintable(new ImpressaoFicha(p), formato);
        if (trabalho.printDialog()) {
            try {
                trabalho.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(pai, "Não foi possível imprimir: " + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Chamado pelo Java para cada página; a ficha cabe em uma página só
    @Override
    public int print(Graphics g, PageFormat formato, int pagina) {
        if (pagina > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(formato.getImageableX(), formato.getImageableY());
        desenhar(g2, (int) formato.getImageableWidth(), (int) formato.getImageableHeight());
        return PAGE_EXISTS;
    }

    // Público para também poder gerar uma prévia em imagem.
    // Se a ficha estiver muito cheia, tudo é reduzido para caber em uma página.
    public void desenhar(Graphics2D g2, int largura, int altura) {
        int disponivel = altura - 14; // espaço acima do rodapé
        int necessario = medirAltura(largura);
        Graphics2D conteudo = (Graphics2D) g2.create();
        if (necessario > disponivel) {
            double escala = (double) disponivel / necessario;
            conteudo.scale(escala, escala);
            desenharConteudo(conteudo, (int) (largura / escala));
        } else {
            desenharConteudo(conteudo, largura);
        }
        conteudo.dispose();

        // Rodapé
        g2.setFont(new Font(Tema.NORMAL.getFamily(), Font.PLAIN, 7));
        g2.setColor(SUAVE);
        g2.drawString("Gerado pelo Fichário de RPG — Trabalho Final de POO", 0, altura - 4);
    }

    // Desenha numa imagem de rascunho só para descobrir a altura total
    private int medirAltura(int largura) {
        BufferedImage rascunho = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rascunho.createGraphics();
        int altura = desenharConteudo(g, largura);
        g.dispose();
        return (int) (altura * 1.03); // pequena folga para diferenças entre tela e impressora
    }

    // Desenha a ficha e devolve até onde chegou (altura usada)
    private int desenharConteudo(Graphics2D g2, int largura) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Personagem p = personagem;
        Color cor = Tema.corDaClasse(p.getTipo());
        String familia = Tema.NORMAL.getFamily();
        int y = 0;

        // Cabeçalho colorido (com a foto, se houver)
        int alturaCabecalho = 64;
        g2.setColor(cor);
        g2.fillRoundRect(0, y, largura, alturaCabecalho, 10, 10);
        int xTexto = 16;
        BufferedImage foto = Fotos.carregar(p.getFoto());
        if (foto != null) {
            Graphics2D gf = (Graphics2D) g2.create();
            gf.setClip(new RoundRectangle2D.Double(8, y + 8, 48, 48, 10, 10));
            Fotos.desenharCobrindo(gf, foto, 8, y + 8, 48, 48);
            gf.dispose();
            g2.setColor(Color.WHITE);
            g2.drawRoundRect(8, y + 8, 48, 48, 10, 10);
            xTexto = 68;
        }
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(familia, Font.BOLD, 20));
        g2.drawString(p.getNome(), xTexto, y + 30);
        g2.setFont(new Font(familia, Font.PLAIN, 10));
        g2.drawString(p.getTipo() + "  ·  " + p.getRaca() + "  ·  Nível " + p.getNivel(), xTexto, y + 48);
        g2.setFont(new Font(familia, Font.BOLD, 8));
        String rotulo = "FICHA DE PERSONAGEM";
        g2.drawString(rotulo, largura - 16 - g2.getFontMetrics().stringWidth(rotulo), y + 20);
        y += alturaCabecalho + 14;

        // Atributos
        y = titulo(g2, "ATRIBUTOS", cor, y, largura, familia);
        String[] nomes = {"Força", "Inteligência", "Defesa", "Destreza"};
        int[] valores = {p.getForca(), p.getInteligencia(), p.getDefesa(), p.getDestreza()};
        int espaco = 8;
        int caixa = (largura - 3 * espaco) / 4;
        for (int i = 0; i < 4; i++) {
            int x = i * (caixa + espaco);
            caixa(g2, x, y, caixa, 56);
            g2.setColor(SUAVE);
            g2.setFont(new Font(familia, Font.BOLD, 8));
            centralizado(g2, nomes[i].toUpperCase(), x + caixa / 2, y + 13);
            g2.setColor(cor);
            g2.setFont(new Font(familia, Font.BOLD, 22));
            centralizado(g2, String.valueOf(valores[i]), x + caixa / 2, y + 42);
        }
        y += 56 + 16;

        // PV e Mana
        y = titulo(g2, "PONTOS DE VIDA E MANA", cor, y, largura, familia);
        int metade = (largura - espaco) / 2;
        recurso(g2, 0, y, metade, "PV", p.getVidaAtual(), p.getVidaMaxima(), p.getFormulaVida(),
                new Color(201, 42, 62), familia);
        recurso(g2, metade + espaco, y, metade, "MANA", p.getManaAtual(), p.getManaMaxima(), p.getFormulaMana(),
                new Color(66, 110, 230), familia);
        y += 62 + 16;

        // Ações
        y = titulo(g2, "AÇÕES", cor, y, largura, familia);
        int[] colunas = {0, 150, 250, 300};   // nome | dano | custo | descrição
        g2.setColor(FUNDO_CINZA);
        g2.fillRect(0, y, largura, 18);
        g2.setColor(SUAVE);
        g2.setFont(new Font(familia, Font.BOLD, 8));
        String[] cabecalho = {"AÇÃO", "DANO", "CUSTO", "DESCRIÇÃO"};
        for (int i = 0; i < 4; i++) {
            g2.drawString(cabecalho[i], colunas[i] + 6, y + 12);
        }
        y += 18;
        List<Acao> acoes = p.getAcoes();
        if (acoes.isEmpty()) {
            g2.setColor(SUAVE);
            g2.setFont(new Font(familia, Font.ITALIC, 9));
            g2.drawString("Nenhuma ação cadastrada.", 6, y + 14);
            y += 22;
        }
        Font fonteNormal = new Font(familia, Font.PLAIN, 9);
        Font fontePequena = new Font(familia, Font.PLAIN, 8);
        for (Acao a : acoes) {
            List<String> linhas = quebrar(a.getDescricao(), g2.getFontMetrics(fonteNormal),
                    largura - colunas[3] - 10, 2);
            int alturaLinha = Math.max(20, 8 + 12 * Math.max(1, linhas.size()));
            g2.setFont(new Font(familia, Font.BOLD, 9));
            g2.setColor(cor);
            g2.drawString(cortar(a.getNome(), g2.getFontMetrics(), colunas[1] - colunas[0] - 10), colunas[0] + 6, y + 14);
            g2.setColor(TEXTO);
            g2.drawString(cortar(a.getDano(), g2.getFontMetrics(), colunas[2] - colunas[1] - 10), colunas[1] + 6, y + 14);
            g2.setFont(fonteNormal);
            g2.drawString(a.getCustoMana() == 0 ? "Grátis" : a.getCustoMana() + " mana", colunas[2] + 6, y + 14);
            g2.setColor(SUAVE);
            for (int i = 0; i < linhas.size(); i++) {
                g2.drawString(linhas.get(i), colunas[3] + 6, y + 14 + 12 * i);
            }
            y += alturaLinha;
            g2.setColor(LINHA);
            g2.drawLine(0, y, largura, y);
        }
        y += 16;

        // Inventário em duas colunas; cada item pode ter uma linha de descrição embaixo
        List<Item> itens = p.getInventario().getItens();
        y = titulo(g2, "INVENTÁRIO  (" + itens.size() + " de " + p.getCapacidadeInventario() + " espaços)",
                cor, y, largura, familia);
        if (itens.isEmpty()) {
            g2.setFont(fonteNormal);
            g2.setColor(SUAVE);
            g2.drawString("Nenhum item.", 6, y + 14);
            y += 22;
        }
        int larguraColuna = (largura - 16) / 2;
        for (int i = 0; i < itens.size(); i += 2) {
            boolean temDescricao = !itens.get(i).getDescricao().isEmpty()
                    || (i + 1 < itens.size() && !itens.get(i + 1).getDescricao().isEmpty());
            int alturaLinha = temDescricao ? 32 : 20;
            for (int j = i; j < i + 2 && j < itens.size(); j++) {
                Item item = itens.get(j);
                int x = (j % 2 == 0) ? 0 : larguraColuna + 16;
                g2.setFont(fonteNormal);
                g2.setColor(TEXTO);
                g2.drawString(cortar(item.getNome(), g2.getFontMetrics(), larguraColuna - 80), x + 6, y + 14);
                String valor = item.getValor() + " moedas";
                g2.drawString(valor, x + larguraColuna - 6 - g2.getFontMetrics().stringWidth(valor), y + 14);
                if (!item.getDescricao().isEmpty()) {
                    g2.setFont(fontePequena);
                    g2.setColor(SUAVE);
                    g2.drawString(cortar(item.getDescricao(), g2.getFontMetrics(), larguraColuna - 12), x + 6, y + 26);
                }
                g2.setColor(LINHA);
                g2.drawLine(x, y + alturaLinha, x + larguraColuna, y + alturaLinha);
            }
            y += alturaLinha;
        }
        g2.setFont(new Font(familia, Font.BOLD, 9));
        g2.setColor(TEXTO);
        String total = "Total: " + p.getInventario().getValorTotal() + " moedas";
        g2.drawString(total, largura - 6 - g2.getFontMetrics().stringWidth(total), y + 16);
        return y + 22;
    }

    // ---------- Auxiliares de desenho ----------

    private int titulo(Graphics2D g2, String texto, Color cor, int y, int largura, String familia) {
        g2.setColor(cor);
        g2.fillRect(0, y, 4, 14);
        g2.setColor(TEXTO);
        g2.setFont(new Font(familia, Font.BOLD, 11));
        g2.drawString(texto, 10, y + 11);
        g2.setColor(LINHA);
        int inicio = 18 + g2.getFontMetrics().stringWidth(texto);
        g2.drawLine(inicio, y + 7, largura, y + 7);
        return y + 22;
    }

    private void caixa(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(FUNDO_CINZA);
        g2.fillRoundRect(x, y, w, h, 8, 8);
        g2.setColor(LINHA);
        g2.drawRoundRect(x, y, w, h, 8, 8);
    }

    private void recurso(Graphics2D g2, int x, int y, int w, String nome, int atual, int maximo,
                         String formula, Color cor, String familia) {
        caixa(g2, x, y, w, 62);
        g2.setColor(cor);
        g2.setFont(new Font(familia, Font.BOLD, 9));
        g2.drawString(nome, x + 10, y + 15);
        g2.setFont(new Font(familia, Font.BOLD, 18));
        g2.setColor(TEXTO);
        g2.drawString(atual + " / " + maximo, x + 10, y + 36);
        // barrinha
        g2.setColor(LINHA);
        g2.fillRoundRect(x + 10, y + 42, w - 20, 5, 5, 5);
        g2.setColor(cor);
        int preenchido = maximo > 0 ? (w - 20) * atual / maximo : 0;
        g2.fillRoundRect(x + 10, y + 42, preenchido, 5, 5, 5);
        g2.setColor(SUAVE);
        g2.setFont(new Font(familia, Font.PLAIN, 7));
        g2.drawString(cortar(formula, g2.getFontMetrics(), w - 20), x + 10, y + 57);
        g2.setStroke(new BasicStroke(1f));
    }

    private void centralizado(Graphics2D g2, String texto, int cx, int baseline) {
        g2.drawString(texto, cx - g2.getFontMetrics().stringWidth(texto) / 2, baseline);
    }

    // Corta o texto com "…" se não couber na largura
    private String cortar(String texto, FontMetrics fm, int largura) {
        if (fm.stringWidth(texto) <= largura) {
            return texto;
        }
        String resultado = texto;
        while (resultado.length() > 1 && fm.stringWidth(resultado + "…") > largura) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado + "…";
    }

    // Quebra o texto em linhas que caibam na largura (no máximo maxLinhas)
    private List<String> quebrar(String texto, FontMetrics fm, int largura, int maxLinhas) {
        List<String> linhas = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (String palavra : texto.split(" ")) {
            String tentativa = atual.length() == 0 ? palavra : atual + " " + palavra;
            if (fm.stringWidth(tentativa) <= largura) {
                atual = new StringBuilder(tentativa);
            } else {
                if (atual.length() > 0) {
                    linhas.add(atual.toString());
                }
                atual = new StringBuilder(palavra);
            }
        }
        if (atual.length() > 0) {
            linhas.add(atual.toString());
        }
        if (linhas.size() > maxLinhas) {
            List<String> curtas = new ArrayList<>(linhas.subList(0, maxLinhas));
            curtas.set(maxLinhas - 1, cortar(curtas.get(maxLinhas - 1) + " …", fm, largura));
            return curtas;
        }
        for (int i = 0; i < linhas.size(); i++) {
            linhas.set(i, cortar(linhas.get(i), fm, largura));
        }
        return linhas;
    }
}
