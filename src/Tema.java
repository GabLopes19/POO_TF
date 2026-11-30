import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

// Cores, fontes e utilidades visuais usadas por todas as janelas.
public class Tema {

    // ---------- Paleta ----------
    public static final Color FUNDO = new Color(12, 11, 20);
    public static final Color RAIL = new Color(8, 8, 14);
    public static final Color SUPERFICIE = new Color(20, 18, 32);
    public static final Color SUPERFICIE_2 = new Color(29, 26, 45);
    public static final Color BORDA = new Color(43, 39, 64);
    public static final Color TEXTO = new Color(237, 234, 246);
    public static final Color TEXTO_SUAVE = new Color(150, 144, 175);
    public static final Color DESTAQUE = new Color(215, 38, 61);   // carmim
    public static final Color OURO = new Color(226, 172, 72);
    public static final Color VIDA = new Color(201, 42, 62);
    public static final Color MANA = new Color(66, 110, 230);
    public static final Color SUCESSO = new Color(56, 178, 120);

    // ---------- Fontes ----------
    private static final String FAMILIA = escolherFamilia();
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 26);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.BOLD, 15);
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font NEGRITO = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font PEQUENA = new Font(FAMILIA, Font.BOLD, 11);
    public static final Font NUMERO = new Font(FAMILIA, Font.BOLD, 20);
    public static final Font FAIXA = new Font(Font.SERIF, Font.BOLD, 18);

    private Tema() {
    }

    private static String escolherFamilia() {
        String[] preferidas = {"Segoe UI", "Inter", "Roboto", "Helvetica Neue", "Arial"};
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferida : preferidas) {
            for (String instalada : instaladas) {
                if (instalada.equals(preferida)) {
                    return preferida;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    // Cor de cada classe de RPG
    public static Color corDaClasse(String tipo) {
        switch (tipo) {
            case "Mago":
                return new Color(139, 92, 246);
            case "Guerreiro":
                return new Color(215, 38, 61);
            case "Atirador":
                return new Color(52, 168, 110);
            case "Assassino":
                return new Color(90, 150, 200);
            case "Paladino":
                return new Color(226, 172, 72);
            default:
                return DESTAQUE;
        }
    }

    // Deve ser chamado antes de criar qualquer janela
    public static void aplicarGlobal() {
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("OptionPane.background", FUNDO);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Button.background", SUPERFICIE_2);
        UIManager.put("Button.foreground", TEXTO);
        UIManager.put("Button.select", BORDA);
        UIManager.put("Button.focus", SUPERFICIE_2);
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                new LineBorder(BORDA), new EmptyBorder(6, 14, 6, 14)));
        UIManager.put("TextField.background", SUPERFICIE_2);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", TEXTO);
        UIManager.put("TextField.selectionBackground", DESTAQUE);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("FormattedTextField.selectionBackground", DESTAQUE);
        UIManager.put("FormattedTextField.selectionForeground", Color.WHITE);
        UIManager.put("TextArea.selectionBackground", DESTAQUE);
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
        UIManager.put("FormattedTextField.background", SUPERFICIE_2);
        UIManager.put("FormattedTextField.foreground", TEXTO);
        UIManager.put("FormattedTextField.caretForeground", TEXTO);
        UIManager.put("ComboBox.background", SUPERFICIE_2);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", DESTAQUE);
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("ComboBox.buttonBackground", SUPERFICIE_2);
        UIManager.put("ComboBox.disabledBackground", SUPERFICIE);
        UIManager.put("ComboBox.disabledForeground", TEXTO_SUAVE);
        UIManager.put("List.background", SUPERFICIE);
        UIManager.put("List.foreground", TEXTO);
        UIManager.put("Spinner.background", SUPERFICIE_2);
        UIManager.put("ScrollPane.background", FUNDO);
        UIManager.put("Viewport.background", FUNDO);
        UIManager.put("ToolTip.background", SUPERFICIE_2);
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("ToolTip.border", new LineBorder(BORDA));
    }

    // ---------- Fábricas de componentes ----------

    public static JLabel rotulo(String texto, Font fonte, Color cor) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte);
        l.setForeground(cor);
        return l;
    }

    // Rótulo pequeno em maiúsculas, usado como legenda
    public static JLabel legenda(String texto) {
        return rotulo(texto.toUpperCase(), PEQUENA, TEXTO_SUAVE);
    }

    public static void estilizarCampo(JComponent campo) {
        campo.setBackground(SUPERFICIE_2);
        campo.setForeground(TEXTO);
        campo.setFont(NORMAL);
        if (campo instanceof JTextField) {
            ((JTextField) campo).setCaretColor(TEXTO);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDA, 1, true), new EmptyBorder(7, 10, 7, 10)));
        } else {
            campo.setBorder(new LineBorder(BORDA, 1, true));
        }
        if (campo instanceof JComboBox) {
            JComboBox<?> combo = (JComboBox<?>) campo;
            combo.setUI(new ComboEscuroUI());
            combo.setRenderer(new RenderizadorCombo());
            combo.setBorder(new LineBorder(BORDA, 1, true));
        }
    }

    public static JScrollPane rolagem(Component conteudo) {
        JScrollPane s = new JScrollPane(conteudo);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        s.getVerticalScrollBar().setUI(new BarraRolagemUI());
        s.getHorizontalScrollBar().setUI(new BarraRolagemUI());
        s.getVerticalScrollBar().setUnitIncrement(16);
        s.getVerticalScrollBar().setOpaque(false);
        s.getHorizontalScrollBar().setOpaque(false);
        s.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        s.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        return s;
    }

    // Faz um componente não crescer na vertical dentro de um BoxLayout
    public static void travarAltura(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // ---------- Desenho ----------

    // Graphics2D com antisserrilhado (bordas suaves). Quem chama deve dar dispose().
    public static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    // Escreve o texto centralizado no ponto (cx, cy)
    public static void textoCentralizado(Graphics2D g2, String texto, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        int x = cx - fm.stringWidth(texto) / 2;
        int y = cy + (fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(texto, x, y);
    }

    public static Color comTransparencia(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa);
    }

    // Itens dos combos: fundo escuro, sem a borda de foco clara do Swing
    private static class RenderizadorCombo extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean selecionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, selecionado, false);
            setBorder(new EmptyBorder(6, 10, 6, 10));
            setFont(NORMAL);
            setForeground(TEXTO);
            setBackground(selecionado && indice >= 0 ? DESTAQUE : SUPERFICIE_2);
            return this;
        }
    }

    // Combo sem os efeitos do visual padrão (borda clara), com seta discreta
    private static class ComboEscuroUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton seta = new BasicArrowButton(BasicArrowButton.SOUTH, SUPERFICIE_2, SUPERFICIE_2, TEXTO_SUAVE, SUPERFICIE_2);
            seta.setBorder(new EmptyBorder(0, 0, 0, 0));
            return seta;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle limites, boolean temFoco) {
            g.setColor(SUPERFICIE_2);
            g.fillRect(limites.x, limites.y, limites.width, limites.height);
        }
    }

    // Barra de rolagem fina, sem setas
    private static class BarraRolagemUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDA;
            trackColor = FUNDO;
        }

        @Override
        protected JButton createDecreaseButton(int orientacao) {
            return botaoInvisivel();
        }

        @Override
        protected JButton createIncreaseButton(int orientacao) {
            return botaoInvisivel();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            // trilho transparente
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = suave(g);
            g2.setColor(BORDA);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }

        private JButton botaoInvisivel() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
    }
}
