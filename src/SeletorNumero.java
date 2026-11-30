import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.function.IntConsumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

// Botões − e + para o jogador escolher um valor.
// Opcionalmente mostra o valor no meio, como rótulo ou como campo digitável.
public class SeletorNumero extends JPanel {

    public enum Modo {
        SO_BOTOES,   // só − e +
        ROTULO,      // − valor +
        DIGITAVEL    // − [campo] +  (Enter ou sair do campo confirma)
    }

    // aoMudar recebe o NOVO valor escolhido; é quem chama que valida
    public SeletorNumero(int valor, int minimo, int maximo, Modo modo, IntConsumer aoMudar) {
        super(new BorderLayout(6, 0));
        setOpaque(false);

        BotaoTema menos = botao("−");
        BotaoTema mais = botao("+");
        menos.setEnabled(valor > minimo);
        mais.setEnabled(valor < maximo);
        menos.addActionListener(e -> aoMudar.accept(valor - 1));
        mais.addActionListener(e -> aoMudar.accept(valor + 1));
        add(menos, BorderLayout.WEST);
        add(mais, BorderLayout.EAST);

        if (modo == Modo.ROTULO) {
            JLabel rotulo = Tema.rotulo(String.valueOf(valor), Tema.NUMERO, Tema.TEXTO);
            rotulo.setHorizontalAlignment(SwingConstants.CENTER);
            add(rotulo, BorderLayout.CENTER);
        } else if (modo == Modo.DIGITAVEL) {
            JTextField campo = new JTextField(String.valueOf(valor), 3);
            Tema.estilizarCampo(campo);
            campo.setFont(Tema.SUBTITULO);
            campo.setHorizontalAlignment(JTextField.CENTER);
            campo.setBorder(new EmptyBorder(4, 4, 4, 4));
            Runnable confirmar = () -> {
                String texto = campo.getText().trim();
                try {
                    int novo = Integer.parseInt(texto);
                    if (novo != valor) {
                        aoMudar.accept(novo);
                    }
                } catch (NumberFormatException ex) {
                    campo.setText(String.valueOf(valor)); // não é número: volta ao valor atual
                }
            };
            campo.addActionListener(e -> confirmar.run());
            campo.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    confirmar.run();
                }
            });
            add(campo, BorderLayout.CENTER);
        }
    }

    private BotaoTema botao(String texto) {
        BotaoTema b = new BotaoTema(texto);
        b.setFont(Tema.SUBTITULO);
        b.setBorder(new EmptyBorder(4, 0, 4, 0));
        b.setPreferredSize(new Dimension(34, 30));
        return b;
    }
}
