import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.IntConsumer;
import javax.swing.JButton;
import javax.swing.JPanel;

// Legenda + barra com setas para diminuir/aumentar (como na ficha de referência).
public class ControleRecurso extends JPanel {

    private BarraRecurso barra;

    // aoAjustar recebe -passo ou +passo quando uma seta é clicada
    public ControleRecurso(String nome, Color cor, int passo, IntConsumer aoAjustar) {
        super(new BorderLayout(0, 6));
        setOpaque(false);
        barra = new BarraRecurso(cor);
        barra.setPreferredSize(new Dimension(200, 38));

        JPanel linha = new JPanel(new BorderLayout());
        linha.setOpaque(false);
        linha.add(seta("‹", () -> aoAjustar.accept(-passo)), BorderLayout.WEST);
        linha.add(barra, BorderLayout.CENTER);
        linha.add(seta("›", () -> aoAjustar.accept(passo)), BorderLayout.EAST);

        add(Tema.rotulo(nome, Tema.NEGRITO, Tema.TEXTO_SUAVE), BorderLayout.NORTH);
        add(linha, BorderLayout.CENTER);
    }

    public void setValores(int atual, int maximo) {
        barra.setValores(atual, maximo);
    }

    private JButton seta(String simbolo, Runnable acao) {
        JButton b = new JButton(simbolo) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suave(g);
                g2.setColor(getModel().isRollover() ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                g2.setFont(Tema.NUMERO);
                Tema.textoCentralizado(g2, getText(), getWidth() / 2, getHeight() / 2 - 1);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(30, 38));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> acao.run());
        return b;
    }
}
