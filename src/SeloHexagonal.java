import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.swing.JComponent;

// "Dado" hexagonal com um valor no centro — mostra os atributos.
public class SeloHexagonal extends JComponent {

    private String valor;
    private Color cor;

    public SeloHexagonal(String valor, Color cor, int tamanho) {
        this.valor = valor;
        this.cor = cor;
        setPreferredSize(new Dimension(tamanho, tamanho));
    }

    public void setValor(String valor) {
        this.valor = valor;
        repaint();
    }

    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int r = Math.min(getWidth(), getHeight()) / 2 - 2;

        // Vértices do hexágono (ponta para cima)
        int[] xs = new int[6];
        int[] ys = new int[6];
        for (int i = 0; i < 6; i++) {
            double angulo = Math.toRadians(-90 + 60 * i);
            xs[i] = cx + (int) Math.round(r * Math.cos(angulo));
            ys[i] = cy + (int) Math.round(r * Math.sin(angulo));
        }
        Polygon hexagono = new Polygon(xs, ys, 6);

        g2.setColor(cor.darker());
        g2.fillPolygon(hexagono);

        // Face de cima mais clara, dando volume de "dado"
        int ri = (int) (r * 0.55);
        int[] fx = new int[6];
        int[] fy = new int[6];
        for (int i = 0; i < 6; i++) {
            double angulo = Math.toRadians(-90 + 60 * i);
            fx[i] = cx + (int) Math.round(ri * Math.cos(angulo));
            fy[i] = cy + (int) Math.round(ri * Math.sin(angulo));
        }
        g2.setColor(cor);
        g2.fillPolygon(fx, fy, 6);

        // Arestas ligando a face ao contorno
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Tema.comTransparencia(Color.WHITE, 45));
        for (int i = 0; i < 6; i++) {
            g2.drawLine(fx[i], fy[i], xs[i], ys[i]);
        }
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(cor.brighter());
        g2.drawPolygon(hexagono);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Tema.NUMERO.getFamily(), Font.BOLD, Math.max(11, r * 2 / 3)));
        Tema.textoCentralizado(g2, valor, cx, cy);
        g2.dispose();
    }
}
