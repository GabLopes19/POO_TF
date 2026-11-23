import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

// Cabeçalho de aba: texto em maiúsculas com sublinhado carmim quando selecionada.
public class BotaoAba extends JButton {

    private boolean selecionada;

    public BotaoAba(String texto) {
        super(texto.toUpperCase());
        setFont(Tema.PEQUENA);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setBorder(new EmptyBorder(14, 10, 14, 10));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setSelecionada(boolean selecionada) {
        this.selecionada = selecionada;
        setForeground(selecionada ? Tema.TEXTO : Tema.TEXTO_SUAVE);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        if (selecionada) {
            g2.setColor(Tema.comTransparencia(Tema.DESTAQUE, 40));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Tema.DESTAQUE);
            g2.fillRect(0, getHeight() - 2, getWidth(), 2);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
