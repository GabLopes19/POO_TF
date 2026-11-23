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

// Janela auxiliar para criar ou editar uma ação (nome, dano, custo e descrição).
public class JanelaAcao extends JDialog {

    private Personagem personagem;
    private Acao acao;      // null = criando uma nova
    private boolean salvo;

    private JTextField campoNome;
    private JTextField campoDano;
    private JSpinner spinnerCusto;
    private JTextArea campoDescricao;

    public JanelaAcao(Component origem, Personagem personagem, Acao acao) {
        super(SwingUtilities.getWindowAncestor(origem),
                acao == null ? "Nova ação" : "Editar ação", ModalityType.APPLICATION_MODAL);
        this.personagem = personagem;
        this.acao = acao;

        campoNome = new JTextField(acao == null ? "" : acao.getNome());
        campoDano = new JTextField(acao == null ? "" : acao.getDano());
        spinnerCusto = new JSpinner(new SpinnerNumberModel(acao == null ? 0 : acao.getCustoMana(),
                0, Acao.CUSTO_MAXIMO, 1));
        campoDescricao = new JTextArea(acao == null ? "" : acao.getDescricao(), 4, 30);
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        Tema.estilizarCampo(campoNome);
        Tema.estilizarCampo(campoDano);
        Tema.estilizarCampo(spinnerCusto);
        Tema.estilizarCampo(((JSpinner.DefaultEditor) spinnerCusto.getEditor()).getTextField());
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

        adicionar(form, Tema.rotulo(acao == null ? "Nova ação" : "Editar ação", Tema.TITULO, Tema.TEXTO), 2);
        adicionar(form, Tema.rotulo("Ação de " + personagem.getNome() + " (" + personagem.getTipo() + ")",
                Tema.NORMAL, Tema.TEXTO_SUAVE), 20);
        adicionar(form, Tema.legenda("Nome da ação"), 6);
        adicionar(form, campoNome, 14);

        JPanel linha = new JPanel(new GridLayout(2, 2, 12, 6));
        linha.setOpaque(false);
        linha.add(Tema.legenda("Dano (ex.: 2d6 + FOR)"));
        linha.add(Tema.legenda("Custo de mana"));
        linha.add(campoDano);
        linha.add(spinnerCusto);
        adicionar(form, linha, 14);

        adicionar(form, Tema.legenda("Descrição"), 6);
        adicionar(form, moldura, 22);

        BotaoTema cancelar = new BotaoTema("Cancelar");
        BotaoTema salvar = new BotaoTema("Salvar ação", BotaoTema.Estilo.PRIMARIO);
        salvar.setCor(Tema.corDaClasse(personagem.getTipo()));
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(salvar);
        adicionar(form, botoes, 0);
        form.add(Box.createVerticalGlue());

        cancelar.addActionListener(e -> dispose());
        salvar.addActionListener(e -> salvar());

        setContentPane(form);
        setSize(new Dimension(480, 470));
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
                spinnerCusto.commitEdit(); // considera o número digitado
            } catch (java.text.ParseException ignorado) {
                // mantém o último valor válido
            }
            int custo = (Integer) spinnerCusto.getValue();
            // Valida tudo antes, criando uma ação temporária
            Acao novo = new Acao(campoNome.getText(), campoDano.getText(), custo, campoDescricao.getText());
            if (acao == null) {
                personagem.adicionarAcao(novo);
            } else {
                acao.setNome(novo.getNome());
                acao.setDano(novo.getDano());
                acao.setCustoMana(novo.getCustoMana());
                acao.setDescricao(novo.getDescricao());
            }
            salvo = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }
}
