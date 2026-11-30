// Ação (ataque, magia, habilidade...) criada e nomeada pelo jogador.
public class Acao {

    public static final int CUSTO_MAXIMO = 99;

    private String nome;
    private String dano;       // texto livre, ex.: "2d6 + FOR" ou "12"
    private int custoMana;
    private String descricao;

    public Acao(String nome, String dano, int custoMana, String descricao) {
        setNome(nome);
        setDano(dano);
        setCustoMana(custoMana);
        setDescricao(descricao);
    }

    // ';' separa os campos no arquivo e cada ação ocupa uma linha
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
        if (limpo.length() < 2) {
            throw new IllegalArgumentException("O nome da ação precisa ter pelo menos 2 caracteres.");
        }
        this.nome = limpo;
    }

    public String getDano() {
        return dano;
    }

    public void setDano(String dano) {
        String limpo = limpar(dano);
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("Informe o dano da ação (ex.: 2d6 + FOR).");
        }
        this.dano = limpo;
    }

    public int getCustoMana() {
        return custoMana;
    }

    public void setCustoMana(int custoMana) {
        if (custoMana < 0 || custoMana > CUSTO_MAXIMO) {
            throw new IllegalArgumentException("O custo de mana deve ficar entre 0 e " + CUSTO_MAXIMO + ".");
        }
        this.custoMana = custoMana;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = limpar(descricao);
    }

    @Override
    public String toString() {
        return nome + " (" + dano + ", " + custoMana + " mana)";
    }
}
