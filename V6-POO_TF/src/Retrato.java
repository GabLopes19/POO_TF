import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

// Cartão grande de retrato: foto do personagem (ou a inicial na cor da classe) e o nome.
public class Retrato extends JComponent {

    private Personagem personagem;

    public Retrato() {
        setPreferredSize(new Dimension(280, 300));
    }

    public void setPersonagem(Personagem p) {
        personagem = p;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (personagem == null) {
            return;
        }
        Graphics2D g2 = Tema.suave(g);
        int w = getWidth();
        int h = getHeight();
        Color cor = Tema.corDaClasse(personagem.getTipo());
        Shape forma = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 18, 18);

        g2.setClip(forma);
        BufferedImage foto = Fotos.carregar(personagem.getFoto());
        if (foto != null) {
            // Foto do jogador + escurecimento embaixo para o nome ficar legível
            Fotos.desenharCobrindo(g2, foto, 0, 0, w, h);
            g2.setPaint(new GradientPaint(0, h * 0.45f, Tema.comTransparencia(Color.BLACK, 0),
                    0, h, Tema.comTransparencia(Color.BLACK, 210)));
            g2.fillRect(0, 0, w, h);
        } else {
            // Sem foto: fundo na cor da classe com a inicial gigante
            g2.setPaint(new GradientPaint(0, 0, Tema.comTransparencia(cor, 150), 0, h, Tema.SUPERFICIE));
            g2.fillRect(0, 0, w, h);
            g2.setFont(new Font(Font.SERIF, Font.BOLD, (int) (h * 0.8)));
            g2.setColor(Tema.comTransparencia(Color.WHITE, 28));
            Tema.textoCentralizado(g2, personagem.getNome().substring(0, 1).toUpperCase(), w / 2, h / 2 - 10);
        }

        // Etiqueta com a classe no canto
        g2.setClip(null);
        g2.setColor(Tema.comTransparencia(Color.BLACK, 90));
        g2.fillRoundRect(14, 14, 92, 26, 12, 12);
        g2.setColor(Tema.TEXTO);
        g2.setFont(Tema.PEQUENA);
        Tema.textoCentralizado(g2, personagem.getTipo().toUpperCase(), 60, 27);

        // Nome e subtítulo no rodapé
        g2.setFont(Tema.TITULO);
        g2.setColor(Color.WHITE);
        g2.drawString(personagem.getNome(), 18, h - 38);
        g2.setFont(Tema.NEGRITO);
        g2.setColor(Tema.comTransparencia(Color.WHITE, 190));
        g2.drawString(personagem.getRaca() + "  ·  Nível " + personagem.getNivel(), 18, h - 16);

        g2.setColor(Tema.comTransparencia(cor, 160));
        g2.draw(forma);
        g2.dispose();
    }
}
