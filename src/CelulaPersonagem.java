import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;

// Desenha cada personagem na lista lateral.
public class CelulaPersonagem extends JPanel implements ListCellRenderer<Personagem> {

    private Avatar avatar;
    private JLabel nome;
    private JLabel detalhe;
    private JLabel nivel;
    private boolean selecionado;
    private Color corClasse = Tema.DESTAQUE;

    public CelulaPersonagem() {
        super(new BorderLayout(12, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 14, 8, 14));
        avatar = new Avatar(42);
        nome = Tema.rotulo("", Tema.SUBTITULO, Tema.TEXTO);
        detalhe = Tema.rotulo("", Tema.NORMAL, Tema.TEXTO_SUAVE);
        nivel = Tema.rotulo("", Tema.PEQUENA, Tema.OURO);

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(nome);
        textos.add(detalhe);

        add(avatar, BorderLayout.WEST);
        add(textos, BorderLayout.CENTER);
        add(nivel, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Personagem> lista, Personagem p,
                                                  int indice, boolean isSelected, boolean temFoco) {
        avatar.setPersonagem(p);
        nome.setText(p.getNome());
        detalhe.setText(p.getTipo() + " · " + p.getRaca());
        nivel.setText("NV " + p.getNivel());
        corClasse = Tema.corDaClasse(p.getTipo());
        selecionado = isSelected;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (selecionado) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(Tema.SUPERFICIE_2);
            g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 12, 12);
            g2.setColor(corClasse);
            g2.fillRoundRect(6, 12, 4, getHeight() - 24, 4, 4);
            g2.dispose();
        }
    }
}
