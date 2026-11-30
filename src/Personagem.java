import java.util.ArrayList;
import java.util.List;

// Superclasse abstrata da hierarquia.
// Os atributos são escolhidos pelo jogador; PV e Mana máximos são CALCULADOS
// a partir dos valores de cada classe (métodos abstratos, polimorfismo).
public abstract class Personagem implements Comparable<Personagem> {

    public static final int TAMANHO_MINIMO_NOME = 1;
    public static final int CAPACIDADE_BASE = 2; // espaços do inventário antes de somar a Força
    public static final int ATRIBUTO_MINIMO = 0;
    public static final int ATRIBUTO_MAXIMO = 10;
    public static final int NIVEL_MAXIMO = 20;
    public static final int MAXIMO_ACOES = 8;

    private String nome;
    private Raca raca;
    private int nivel;

    private int forca;
    private int inteligencia;
    private int defesa;
    private int destreza;

    private int vidaAtual;
    private int manaAtual;

    private Inventario inventario;
    private List<Acao> acoes;
    private String foto; // caminho da imagem do avatar ("" = sem foto)

    protected Personagem(String nome, Raca raca) {
        setNome(nome);
        setRaca(raca);
        this.nivel = 1;
        this.forca = 1;
        this.inteligencia = 1;
        this.defesa = 1;
        this.destreza = 1;
        this.vidaAtual = getVidaMaxima();
        this.manaAtual = getManaMaxima();
        this.inventario = new Inventario();
        this.acoes = new ArrayList<>();
        this.foto = "";
    }

    // ---------- Métodos abstratos (cada classe define seus valores) ----------

    public abstract String getTipo();

    public abstract int getVidaInicial();

    public abstract int getManaInicial();

    public abstract int getVidaPorNivel();

    public abstract int getManaPorNivel();

    // Ações sugeridas ao criar um personagem novo
    public abstract List<Acao> criarAcoesIniciais();

    // ---------- Cálculos ----------

    // PV = inicial da classe + Força + (PV por nível × níveis acima do 1º)
    public int getVidaMaxima() {
        return getVidaInicial() + forca + getVidaPorNivel() * (nivel - 1);
    }

    // Mana = inicial da classe + Inteligência + (Mana por nível × níveis acima do 1º)
    public int getManaMaxima() {
        return getManaInicial() + inteligencia + getManaPorNivel() * (nivel - 1);
    }

    // Texto explicando a conta, mostrado na ficha e na exportação
    public String getFormulaVida() {
        return getVidaInicial() + " (classe) + " + forca + " (FOR) + " + getVidaPorNivel() + " × "
                + (nivel - 1) + " (níveis) = " + getVidaMaxima();
    }

    public String getFormulaMana() {
        return getManaInicial() + " (classe) + " + inteligencia + " (INT) + " + getManaPorNivel() + " × "
                + (nivel - 1) + " (níveis) = " + getManaMaxima();
    }

    // Capacidade do inventário = 2 (base) + Força
    public int getCapacidadeInventario() {
        return CAPACIDADE_BASE + forca;
    }

    public int getSomaAtributos() {
        return forca + inteligencia + defesa + destreza;
    }

    // Quando o máximo muda: se estava cheio continua cheio; senão só limita ao novo máximo
    private void ajustarAtuais(int vidaMaxAntes, int manaMaxAntes) {
        if (vidaAtual >= vidaMaxAntes) {
            vidaAtual = getVidaMaxima();
        } else {
            vidaAtual = Math.min(vidaAtual, getVidaMaxima());
        }
        if (manaAtual >= manaMaxAntes) {
            manaAtual = getManaMaxima();
        } else {
            manaAtual = Math.min(manaAtual, getManaMaxima());
        }
    }

    private int validarAtributo(String nomeAtributo, int valor) {
        if (valor < ATRIBUTO_MINIMO || valor > ATRIBUTO_MAXIMO) {
            throw new IllegalArgumentException(nomeAtributo + " deve ficar entre "
                    + ATRIBUTO_MINIMO + " e " + ATRIBUTO_MAXIMO + ".");
        }
        return valor;
    }

    // ---------- Vida e mana atuais (ajustadas pelas setas da ficha) ----------

    public void ajustarVida(int delta) {
        setVidaAtual(vidaAtual + delta);
    }

    public void ajustarMana(int delta) {
        setManaAtual(manaAtual + delta);
    }

    public void setVidaAtual(int valor) {
        vidaAtual = Math.max(0, Math.min(getVidaMaxima(), valor));
    }

    public void setManaAtual(int valor) {
        manaAtual = Math.max(0, Math.min(getManaMaxima(), valor));
    }

    // ---------- Ações ----------

    public void adicionarAcoesIniciais() {
        for (Acao a : criarAcoesIniciais()) {
            adicionarAcao(a);
        }
    }

    public void adicionarAcao(Acao acao) {
        if (acao == null) {
            throw new IllegalArgumentException("Ação inválida.");
        }
        if (acoes.size() >= MAXIMO_ACOES) {
            throw new IllegalArgumentException("Limite de " + MAXIMO_ACOES + " ações atingido.");
        }
        acoes.add(acao);
    }

    public boolean removerAcao(Acao acao) {
        return acoes.remove(acao);
    }

    // Cópia da lista: quem chama não consegue alterar a lista interna
    public List<Acao> getAcoes() {
        return new ArrayList<>(acoes);
    }

    // ---------- Inventário ----------

    // Único caminho para adicionar itens: confere a capacidade calculada
    public void adicionarItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item inválido.");
        }
        if (inventario.getQuantidadeItens() >= getCapacidadeInventario()) {
            throw new IllegalArgumentException("Inventário cheio: capacidade " + getCapacidadeInventario()
                    + " (2 + Força " + forca + ").");
        }
        inventario.adicionar(item);
    }

    public int getEspacosLivres() {
        return getCapacidadeInventario() - inventario.getQuantidadeItens();
    }

    // ---------- Getters e setters ----------

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < TAMANHO_MINIMO_NOME) {
            throw new IllegalArgumentException(
                    "O nome precisa ter pelo menos " + TAMANHO_MINIMO_NOME + " caracteres.");
        }
        if (nome.contains(";")) {
            throw new IllegalArgumentException("O nome não pode conter ';'.");
        }
        this.nome = nome.trim();
    }

    public Raca getRaca() {
        return raca;
    }

    public void setRaca(Raca raca) {
        if (raca == null) {
            throw new IllegalArgumentException("Escolha uma raça.");
        }
        this.raca = raca;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        if (nivel < 1 || nivel > NIVEL_MAXIMO) {
            throw new NivelInvalidoException(nivel);
        }
        int vidaAntes = getVidaMaxima();
        int manaAntes = getManaMaxima();
        this.nivel = nivel;
        ajustarAtuais(vidaAntes, manaAntes);
    }

    public int getForca() {
        return forca;
    }

    public void setForca(int forca) {
        validarAtributo("Força", forca);
        int itens = inventario == null ? 0 : inventario.getQuantidadeItens();
        if (CAPACIDADE_BASE + forca < itens) {
            throw new IllegalArgumentException("Com Força " + forca + " o inventário comporta só "
                    + (CAPACIDADE_BASE + forca) + " itens, mas há " + itens + ". Remova itens antes.");
        }
        int vidaAntes = getVidaMaxima();
        int manaAntes = getManaMaxima();
        this.forca = forca;
        ajustarAtuais(vidaAntes, manaAntes);
    }

    public int getInteligencia() {
        return inteligencia;
    }

    public void setInteligencia(int inteligencia) {
        int vidaAntes = getVidaMaxima();
        int manaAntes = getManaMaxima();
        this.inteligencia = validarAtributo("Inteligência", inteligencia);
        ajustarAtuais(vidaAntes, manaAntes);
    }

    public int getDefesa() {
        return defesa;
    }

    public void setDefesa(int defesa) {
        this.defesa = validarAtributo("Defesa", defesa);
    }

    public int getDestreza() {
        return destreza;
    }

    public void setDestreza(int destreza) {
        this.destreza = validarAtributo("Destreza", destreza);
    }

    public int getVidaAtual() {
        return vidaAtual;
    }

    public int getManaAtual() {
        return manaAtual;
    }

    public String getFoto() {
        return foto;
    }

    public boolean temFoto() {
        return !foto.isEmpty();
    }

    public void setFoto(String foto) {
        if (foto != null && foto.contains(";")) {
            throw new IllegalArgumentException("O caminho da foto não pode conter ';'.");
        }
        this.foto = foto == null ? "" : foto.trim();
    }

    public Inventario getInventario() {
        return inventario;
    }

    @Override
    public int compareTo(Personagem outro) {
        return this.nome.compareToIgnoreCase(outro.nome);
    }

    @Override
    public String toString() {
        return nome + " (" + getTipo() + " " + raca + ", nível " + nivel + ")";
    }
}
