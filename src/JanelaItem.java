import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

// Janela auxiliar para criar ou editar um item do inventário (nome, valor e descrição).
public class JanelaItem extends JDialog {

    private Personagem personagem;
    private Item item;          // null = criando um novo
    private boolean salvo;

    private JTextField campoNome;
    private JSpinner spinnerValor;
    private JTextArea campoDescricao;

    public JanelaItem(Component origem, Personagem personagem, Item item) {
        super(SwingUtilities.getWindowAncestor(origem),
                item == null ? "Novo item" : "Editar item", ModalityType.APPLICATION_MODAL);
        this.personagem = personagem;
        this.item = item;

        campoNome = new JTextField(item == null ? "" : item.getNome());
        spinnerValor = new JSpinner(new SpinnerNumberModel(item == null ? 0 : item.getValor(), 0, 999999, 1));
        campoDescricao = new JTextArea(item == null ? "" : item.getDescricao(), 4, 30);
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        Tema.estilizarCampo(campoNome);
        Tema.estilizarCampo(spinnerValor);
        Tema.estilizarCampo(((JSpinner.DefaultEditor) spinnerValor.getEditor()).getTextField());
        campoDescricao.setBackground(Tema.SUPERFICIE_2);
        campoDescricao.setForeground(Tema.TEXTO);
        campoDescricao.setCaretColor(Tema.TEXTO);
        campoDescricao.setFont(Tema.NORMAL);
        campoDescricao.setBorder(new EmptyBorder(8, 10, 8, 10));
        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setBorder(new LineBorder(Tema.BORDA, 1, true));
        moldura.add(campoDescricao);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Tema.FUNDO);
        form.setBorder(new EmptyBorder(24, 24, 24, 24));

        adicionar(form, Tema.rotulo(item == null ? "Novo item" : "Editar item", Tema.TITULO, Tema.TEXTO), 2);
        adicionar(form, Tema.rotulo("Inventário de " + personagem.getNome() + "  ·  "
                + personagem.getEspacosLivres() + " espaço(s) livre(s)", Tema.NORMAL, Tema.TEXTO_SUAVE), 20);

        JPanel linha = new JPanel(new GridLayout(2, 2, 12, 6));
        linha.setOpaque(false);
        linha.add(Tema.legenda("Nome do item"));
        linha.add(Tema.legenda("Valor (moedas)"));
        linha.add(campoNome);
        linha.add(spinnerValor);
        adicionar(form, linha, 14);

        adicionar(form, Tema.legenda("Descrição"), 6);
        adicionar(form, moldura, 22);

        BotaoTema cancelar = new BotaoTema("Cancelar");
        BotaoTema salvar = new BotaoTema("Salvar item", BotaoTema.Estilo.PRIMARIO);
        salvar.setCor(Tema.OURO.darker());
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(salvar);
        adicionar(form, botoes, 0);
        form.add(Box.createVerticalGlue());

        cancelar.addActionListener(e -> dispose());
        salvar.addActionListener(e -> salvar());

        setContentPane(form);
        setSize(new Dimension(480, 400));
        setResizable(false);
        setLocationRelativeTo(origem);
    }

    public boolean foiSalvo() {
        return salvo;
    }

    private void adicionar(JPanel destino, JComponent c, int espaco) {
        Tema.travarAltura(c);
        destino.add(c);
        if (espaco > 0) {
            destino.add(Box.createVerticalStrut(espaco));
        }
    }

    private void salvar() {
        try {
            try {
                spinnerValor.commitEdit(); // considera o número digitado
            } catch (java.text.ParseException ignorado) {
                // mantém o último valor válido
            }
            int valor = (Integer) spinnerValor.getValue();
            // Valida tudo antes, criando um item temporário
            Item novo = new Item(campoNome.getText(), valor, campoDescricao.getText());
            if (item == null) {
                personagem.adicionarItem(novo);
            } else {
                item.setNome(novo.getNome());
                item.setValor(novo.getValor());
                item.setDescricao(novo.getDescricao());
            }
            salvo = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }
}
