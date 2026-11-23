import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// Painel com cantos arredondados, usado como "cartão" em toda a interface.
public class PainelCartao extends JPanel {

    private Color corFundo;
    private Color corBorda;

    public PainelCartao() {
        this(Tema.SUPERFICIE);
    }

    public PainelCartao(Color corFundo) {
        super(new BorderLayout(0, 10));
        this.corFundo = corFundo;
        this.corBorda = Tema.BORDA;
        setOpaque(false);
        setBorder(new EmptyBorder(14, 16, 14, 16));
    }

    public void setConteudo(Component c) {
        add(c, BorderLayout.CENTER);
    }

    public void setCorBorda(Color cor) {
        corBorda = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        g2.setColor(corFundo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.setColor(corBorda);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.dispose();
    }
}
