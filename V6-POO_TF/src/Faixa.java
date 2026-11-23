import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

// Título de seção: faixa inclinada em carmim + linha até o fim.
public class Faixa extends JComponent {

    private String texto;

    public Faixa(String texto) {
        this.texto = texto;
        setFont(Tema.FAIXA);
        setPreferredSize(new Dimension(300, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int largura = fm.stringWidth(texto) + 44;
        int h = getHeight() - 6;
        int inclinacao = 12;

        int[] xs = {0, largura, largura - inclinacao, -inclinacao};
        int[] ys = {3, 3, 3 + h, 3 + h};
        xs[3] = 0;
        xs[0] = inclinacao;
        g2.setColor(Tema.DESTAQUE);
        g2.fillPolygon(xs, ys, 4);

        g2.setColor(Tema.comTransparencia(Tema.DESTAQUE, 120));
        g2.fillRect(largura - inclinacao / 2, 3 + h - 2, getWidth() - largura, 2);

        g2.setColor(Tema.TEXTO);
        g2.drawString(texto, inclinacao + 14, 3 + h / 2 + (fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
