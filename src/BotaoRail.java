import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;

// Botão quadrado com ícone desenhado à mão, para a barra lateral.
public class BotaoRail extends JButton {

    public enum Icone {
        FICHAS, NOVO, ESTATISTICAS, SALVAR
    }

    private Icone icone;
    private boolean ativo;

    public BotaoRail(Icone icone, String dica) {
        this.icone = icone;
        setToolTipText(dica);
        setPreferredSize(new Dimension(44, 44));
        setMaximumSize(new Dimension(44, 44));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int w = getWidth();
        int h = getHeight();
        if (ativo) {
            g2.setColor(Tema.DESTAQUE);
            g2.fillRoundRect(2, 2, w - 4, h - 4, 12, 12);
        } else if (getModel().isRollover()) {
            g2.setColor(Tema.SUPERFICIE_2);
            g2.fillRoundRect(2, 2, w - 4, h - 4, 12, 12);
        }
        g2.setColor(ativo || getModel().isRollover() ? Tema.TEXTO : Tema.TEXTO_SUAVE);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = w / 2;
        int cy = h / 2;

        switch (icone) {
            case FICHAS: // cartões empilhados
                g2.drawRoundRect(cx - 8, cy - 9, 16, 18, 4, 4);
                g2.drawLine(cx - 4, cy - 3, cx + 4, cy - 3);
                g2.drawLine(cx - 4, cy + 2, cx + 2, cy + 2);
                break;
            case NOVO: // sinal de mais
                g2.drawLine(cx - 8, cy, cx + 8, cy);
                g2.drawLine(cx, cy - 8, cx, cy + 8);
                break;
            case ESTATISTICAS: // gráfico de barras
                g2.drawLine(cx - 7, cy + 8, cx - 7, cy + 1);
                g2.drawLine(cx, cy + 8, cx, cy - 8);
                g2.drawLine(cx + 7, cy + 8, cx + 7, cy - 3);
                break;
            case SALVAR: // disquete
                g2.drawRoundRect(cx - 8, cy - 8, 16, 16, 3, 3);
                g2.drawRect(cx - 4, cy - 8, 8, 5);
                g2.drawLine(cx - 4, cy + 4, cx + 4, cy + 4);
                break;
        }
        g2.dispose();
    }
}
