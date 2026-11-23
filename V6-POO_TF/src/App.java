import java.io.FileNotFoundException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Ponto de entrada: carrega os dados (ou os exemplos) e abre a janela principal.
public class App {

    public static void main(String[] args) {
        Tema.aplicarGlobal(); // cores das janelas e diálogos
        Fichario fichario = new Fichario();
        Persistencia persistencia = new Persistencia("personagens.txt", "acoes.txt", "itens.txt");

        if (persistencia.existeArquivo()) {
            try {
                int erros = persistencia.carregar(fichario);
                if (erros > 0) {
                    JOptionPane.showMessageDialog(null, erros + " linha(s) com erro foram ignoradas.");
                }
            } catch (FileNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Não foi possível ler os arquivos: " + e.getMessage());
            }
        }
        if (fichario.contarTotal() == 0) {
            Persistencia.carregarExemplos(fichario);
        }

        SwingUtilities.invokeLater(() -> new JanelaPrincipal(fichario, persistencia).setVisible(true));
    }
}
