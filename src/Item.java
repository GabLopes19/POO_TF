public class Item {
    private String nome;
    private int valor;
    private String descricao;

    public Item(String nome, int valor) {
        this(nome, valor, "");
    }

    public Item(String nome, int valor, String descricao) {
        setNome(nome);
        setValor(valor);
        setDescricao(descricao);
    }

    // ';' separa os campos no arquivo e cada item ocupa uma linha
    private static String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(';', ',').replace('\n', ' ').replace('\r', ' ').trim();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        String limpo = limpar(nome);
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("O item precisa de um nome.");
        }
        this.nome = limpo;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("O valor do item não pode ser negativo.");
        }
        this.valor = valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = limpar(descricao);
    }

    @Override
    public String toString() {
        return nome + " (" + valor + " moedas)";
    }
}
