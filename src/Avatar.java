import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

// Círculo com a foto do personagem (ou a inicial, na cor da sua classe).
public class Avatar extends JComponent {

    private String inicial = "?";
    private Color cor = Tema.DESTAQUE;
    private BufferedImage foto;

    public Avatar(int tamanho) {
        setPreferredSize(new Dimension(tamanho, tamanho));
        setMinimumSize(new Dimension(tamanho, tamanho));
    }

    public void setPersonagem(Personagem p) {
        inicial = p.getNome().substring(0, 1).toUpperCase();
        cor = Tema.corDaClasse(p.getTipo());
        foto = Fotos.carregar(p.getFoto());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int d = Math.min(getWidth(), getHeight()) - 3;
        int x = (getWidth() - d) / 2;
        int y = (getHeight() - d) / 2;
        if (foto != null) {
            // Recorta a foto em círculo
            g2.setClip(new Ellipse2D.Double(x, y, d, d));
            Fotos.desenharCobrindo(g2, foto, x, y, d, d);
            g2.setClip(null);
        } else {
            g2.setColor(Tema.comTransparencia(cor, 55));
            g2.fillOval(x, y, d, d);
            g2.setFont(new Font(Tema.NUMERO.getFamily(), Font.BOLD, d * 2 / 5));
            g2.setColor(cor.brighter());
            Tema.textoCentralizado(g2, inicial, getWidth() / 2, getHeight() / 2);
        }
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(cor);
        g2.drawOval(x, y, d, d);
        g2.dispose();
    }
}
