import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

// Botão desenhado por nós (não depende do visual do sistema operacional).
public class BotaoTema extends JButton {

    public enum Estilo {
        PRIMARIO,    // fundo colorido
        SECUNDARIO,  // fundo escuro com borda
        PERIGO       // contorno vermelho
    }

    private Estilo estilo;
    private Color cor;

    public BotaoTema(String texto) {
        this(texto, Estilo.SECUNDARIO);
    }

    public BotaoTema(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        this.cor = Tema.DESTAQUE;
        setFont(Tema.NEGRITO);
        setForeground(estilo == Estilo.PERIGO ? new Color(240, 110, 120) : Tema.TEXTO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(new EmptyBorder(9, 16, 9, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // Muda a cor do estilo PRIMARIO (ex.: cor da classe do personagem)
    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        boolean sobre = getModel().isRollover();
        boolean pressionado = getModel().isPressed();
        if (!isEnabled()) {
            // Botão desativado fica bem apagado, para o jogador perceber que não pode clicar
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        }

        if (estilo == Estilo.PRIMARIO) {
            Color c = cor;
            if (!isEnabled()) {
                c = Tema.SUPERFICIE_2;
            } else if (pressionado) {
                c = cor.darker();
            } else if (sobre) {
                c = cor.brighter();
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        } else if (estilo == Estilo.SECUNDARIO) {
            g2.setColor(sobre && isEnabled() ? Tema.BORDA : Tema.SUPERFICIE_2);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(Tema.BORDA);
            g2.drawRoundRect(0, 0, w, h, 10, 10);
        } else {
            g2.setColor(Tema.comTransparencia(Tema.VIDA, sobre ? 70 : 30));
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(Tema.VIDA);
            g2.drawRoundRect(0, 0, w, h, 10, 10);
        }
        g2.dispose();
        super.paintComponent(g); // desenha o texto
    }
}
