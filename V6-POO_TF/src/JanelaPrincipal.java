import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// Janela principal: barra de ícones | lista de personagens | ficha do selecionado.
public class JanelaPrincipal extends JFrame {

    private Fichario fichario;
    private Persistencia persistencia;

    private DefaultListModel<Personagem> modeloLista;
    private JList<Personagem> lista;
    private JTextField campoBusca;
    private JComboBox<String> comboTipo;
    private JLabel rotuloContagem;
    private PainelFicha ficha;
    private boolean atualizando; // evita eventos enquanto a lista é refeita

    public JanelaPrincipal(Fichario fichario, Persistencia persistencia) {
        super("Fichário de RPG");
        this.fichario = fichario;
        this.persistencia = persistencia;

        getContentPane().setBackground(Tema.FUNDO);
        setLayout(new BorderLayout());

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.add(criarRail(), BorderLayout.WEST);
        esquerda.add(criarListaLateral(), BorderLayout.CENTER);
        add(esquerda, BorderLayout.WEST);

        ficha = new PainelFicha(fichario, this::atualizarLista);
        add(ficha, BorderLayout.CENTER);

        atualizarLista();

        setSize(1360, 800);
        setMinimumSize(new Dimension(1150, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sair();
            }
        });
    }

    // ---------- Barra de ícones ----------

    private JComponent criarRail() {
        JPanel rail = new JPanel();
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setBackground(Tema.RAIL);
        rail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDA), new EmptyBorder(16, 10, 16, 10)));

        SeloHexagonal logo = new SeloHexagonal("F", Tema.DESTAQUE, 44);
        logo.setMinimumSize(new Dimension(44, 44));
        logo.setMaximumSize(new Dimension(44, 44));
        logo.setAlignmentX(CENTER_ALIGNMENT);

        BotaoRail fichas = new BotaoRail(BotaoRail.Icone.FICHAS, "Fichas");
        fichas.setAtivo(true);
        BotaoRail novo = new BotaoRail(BotaoRail.Icone.NOVO, "Novo personagem");
        BotaoRail estatisticas = new BotaoRail(BotaoRail.Icone.ESTATISTICAS, "Estatísticas");
        BotaoRail salvar = new BotaoRail(BotaoRail.Icone.SALVAR, "Salvar");

        fichas.addActionListener(e -> campoBusca.requestFocus());
        novo.addActionListener(e -> abrirCadastro());
        estatisticas.addActionListener(e -> new JanelaEstatisticas(this, fichario).setVisible(true));
        salvar.addActionListener(e -> salvar(true));

        rail.add(logo);
        rail.add(Box.createVerticalStrut(28));
        for (BotaoRail b : new BotaoRail[] {fichas, novo, estatisticas}) {
            b.setAlignmentX(CENTER_ALIGNMENT);
            rail.add(b);
            rail.add(Box.createVerticalStrut(10));
        }
        rail.add(Box.createVerticalGlue());
        salvar.setAlignmentX(CENTER_ALIGNMENT);
        rail.add(salvar);
        return rail;
    }

    // ---------- Lista lateral com busca ----------

    private JComponent criarListaLateral() {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBackground(Tema.SUPERFICIE);
        painel.setPreferredSize(new Dimension(300, 10));
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDA), new EmptyBorder(18, 0, 10, 0)));

        campoBusca = new JTextField();
        Tema.estilizarCampo(campoBusca);
        campoBusca.setToolTipText("Buscar pelo nome");
        comboTipo = new JComboBox<>();
        comboTipo.addItem("Todos");
        for (String tipo : Fichario.TIPOS) {
            comboTipo.addItem(tipo);
        }
        Tema.estilizarCampo(comboTipo);

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);
        topo.setBorder(new EmptyBorder(0, 16, 0, 16));
        JLabel titulo = Tema.rotulo("Fichas", Tema.TITULO, Tema.TEXTO);
        rotuloContagem = Tema.legenda(" ");
        JLabel rotuloBusca = Tema.legenda("Buscar por nome");
        for (JComponent c : new JComponent[] {titulo, rotuloContagem, rotuloBusca, campoBusca, comboTipo}) {
            Tema.travarAltura(c);
        }
        topo.add(titulo);
        topo.add(rotuloContagem);
        topo.add(Box.createVerticalStrut(16));
        topo.add(rotuloBusca);
        topo.add(Box.createVerticalStrut(6));
        topo.add(campoBusca);
        topo.add(Box.createVerticalStrut(8));
        topo.add(comboTipo);

        modeloLista = new DefaultListModel<>();
        lista = new JList<>(modeloLista);
        lista.setCellRenderer(new CelulaPersonagem());
        lista.setFixedCellHeight(64);
        lista.setBackground(Tema.SUPERFICIE);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.addListSelectionListener(e -> {
            if (!atualizando && !e.getValueIsAdjusting()) {
                ficha.mostrar(lista.getSelectedValue());
            }
        });

        BotaoTema novo = new BotaoTema("+ Novo personagem", BotaoTema.Estilo.PRIMARIO);
        novo.addActionListener(e -> abrirCadastro());
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setBorder(new EmptyBorder(0, 16, 0, 16));
        rodape.add(novo);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(Tema.rolagem(lista), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);

        // Busca ao digitar (programação orientada a eventos)
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarLista();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarLista();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarLista();
            }
        });
        comboTipo.addActionListener(e -> atualizarLista());
        return painel;
    }

    // Refaz a lista mantendo o personagem selecionado
    public void atualizarLista() {
        Personagem anterior = lista.getSelectedValue();
        atualizando = true;
        modeloLista.clear();
        for (Personagem p : fichario.buscar(campoBusca.getText(), (String) comboTipo.getSelectedItem())) {
            modeloLista.addElement(p);
        }
        rotuloContagem.setText(modeloLista.size() + " DE " + fichario.contarTotal() + " PERSONAGENS");

        if (anterior != null && modeloLista.contains(anterior)) {
            lista.setSelectedValue(anterior, true);
        } else if (!modeloLista.isEmpty()) {
            lista.setSelectedIndex(0);
        }
        atualizando = false;
        ficha.mostrar(lista.getSelectedValue());
    }

    // ---------- Ações ----------

    private void abrirCadastro() {
        JanelaCadastro cadastro = new JanelaCadastro(this, fichario);
        cadastro.setVisible(true);
        Personagem novo = cadastro.getCriado();
        if (novo != null) {
            campoBusca.setText("");
            comboTipo.setSelectedIndex(0);
            atualizarLista();
            lista.setSelectedValue(novo, true);
        }
    }

    private boolean salvar(boolean avisar) {
        try {
            persistencia.salvar(fichario);
            if (avisar) {
                JOptionPane.showMessageDialog(this, "Dados salvos com sucesso.");
            }
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void sair() {
        int resposta = JOptionPane.showConfirmDialog(this, "Salvar antes de sair?",
                "Sair", JOptionPane.YES_NO_CANCEL_OPTION);
        if (resposta == JOptionPane.CANCEL_OPTION || resposta == JOptionPane.CLOSED_OPTION) {
            return;
        }
        if (resposta == JOptionPane.YES_OPTION && !salvar(false)) {
            return;
        }
        dispose();
        System.exit(0);
    }
}
