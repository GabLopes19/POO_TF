import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

// Barra preenchida proporcionalmente (vida, mana, contagens...).
public class BarraRecurso extends JComponent {

    private int atual;
    private int maximo;
    private Color cor;
    private String texto; // se null, mostra "atual / maximo"
    private Color corTexto = Tema.TEXTO;

    public BarraRecurso(Color cor) {
        this.cor = cor;
        setPreferredSize(new Dimension(200, 34));
        setFont(Tema.NEGRITO);
    }

    public void setValores(int atual, int maximo) {
        this.atual = atual;
        this.maximo = maximo;
        repaint();
    }

    public void setTexto(String texto) {
        this.texto = texto;
        repaint();
    }

    public void setCorTexto(Color corTexto) {
        this.corTexto = corTexto;
        repaint();
    }

    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int w = getWidth();
        int h = getHeight();
        int arco = Math.min(12, h);

        g2.setColor(Tema.SUPERFICIE_2);
        g2.fillRoundRect(0, 0, w, h, arco, arco);

        double fracao = maximo > 0 ? (double) atual / maximo : 0;
        fracao = Math.max(0, Math.min(1, fracao));
        int largura = (int) Math.round(w * fracao);
        if (largura > 0) {
            g2.setColor(cor);
            g2.fillRoundRect(0, 0, Math.max(largura, arco), h, arco, arco);
        }

        if (h >= 18) {
            g2.setColor(corTexto);
            g2.setFont(getFont());
            String t = texto != null ? texto : atual + "  /  " + maximo;
            Tema.textoCentralizado(g2, t, w / 2, h / 2);
        }
        g2.dispose();
    }
}
