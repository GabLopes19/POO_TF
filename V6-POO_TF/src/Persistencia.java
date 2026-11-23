import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// Grava e lê os dados em três arquivos texto separados por ';'
//   personagens.txt -> tipo;nome;raca;nivel;forca;inteligencia;defesa;destreza;vidaAtual;manaAtual;foto
//   acoes.txt     -> nomeDoPersonagem;nomeDaAcao;dano;custoMana;descricao
//   itens.txt       -> nomeDoPersonagem;nomeDoItem;valor;descricao
public class Persistencia {

    private String arquivoPersonagens;
    private String arquivoAcoes;
    private String arquivoItens;

    public Persistencia(String arquivoPersonagens, String arquivoAcoes, String arquivoItens) {
        this.arquivoPersonagens = arquivoPersonagens;
        this.arquivoAcoes = arquivoAcoes;
        this.arquivoItens = arquivoItens;
    }

    public boolean existeArquivo() {
        return new File(arquivoPersonagens).exists();
    }

    public void salvar(Fichario fichario) throws IOException {
        try (PrintWriter saida = new PrintWriter(arquivoPersonagens, "UTF-8")) {
            for (Personagem p : fichario.getTodos()) {
                saida.println(p.getTipo() + ";" + p.getNome() + ";" + p.getRaca().name() + ";" + p.getNivel()
                        + ";" + p.getForca() + ";" + p.getInteligencia() + ";" + p.getDefesa()
                        + ";" + p.getDestreza() + ";" + p.getVidaAtual() + ";" + p.getManaAtual()
                        + ";" + p.getFoto());
            }
        }
        try (PrintWriter saida = new PrintWriter(arquivoAcoes, "UTF-8")) {
            for (Personagem p : fichario.getTodos()) {
                for (Acao a : p.getAcoes()) {
                    saida.println(p.getNome() + ";" + a.getNome() + ";" + a.getDano() + ";"
                            + a.getCustoMana() + ";" + a.getDescricao());
                }
            }
        }
        try (PrintWriter saida = new PrintWriter(arquivoItens, "UTF-8")) {
            for (Personagem p : fichario.getTodos()) {
                for (Item item : p.getInventario().getItens()) {
                    saida.println(p.getNome() + ";" + item.getNome() + ";" + item.getValor() + ";" + item.getDescricao());
                }
            }
        }
    }

    // Devolve quantas linhas foram ignoradas por estarem com erro
    public int carregar(Fichario fichario) throws FileNotFoundException {
        int linhasComErro = 0;

        try (Scanner entrada = new Scanner(new File(arquivoPersonagens), "UTF-8")) {
            while (entrada.hasNextLine()) {
                String linha = entrada.nextLine().trim();
                if (linha.isEmpty()) {
                    continue;
                }
                try {
                    String[] partes = linha.split(";", -1);
                    Personagem p = Fichario.criarPersonagem(partes[0], partes[1], Raca.valueOf(partes[2]));
                    p.setNivel(Integer.parseInt(partes[3]));
                    p.setForca(Integer.parseInt(partes[4]));
                    p.setInteligencia(Integer.parseInt(partes[5]));
                    p.setDefesa(Integer.parseInt(partes[6]));
                    p.setDestreza(Integer.parseInt(partes[7]));
                    p.setVidaAtual(Integer.parseInt(partes[8]));
                    p.setManaAtual(Integer.parseInt(partes[9]));
                    if (partes.length > 10) {
                        p.setFoto(partes[10]);
                    }
                    fichario.adicionar(p);
                } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                    linhasComErro++;
                }
            }
        }

        File acoes = new File(arquivoAcoes);
        if (acoes.exists()) {
            try (Scanner entrada = new Scanner(acoes, "UTF-8")) {
                while (entrada.hasNextLine()) {
                    String linha = entrada.nextLine().trim();
                    if (linha.isEmpty()) {
                        continue;
                    }
                    try {
                        String[] partes = linha.split(";", -1);
                        Personagem dono = fichario.buscarPorNomeExato(partes[0]);
                        if (dono == null) {
                            linhasComErro++;
                        } else {
                            dono.adicionarAcao(new Acao(partes[1], partes[2],
                                    Integer.parseInt(partes[3]), partes[4]));
                        }
                    } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                        linhasComErro++;
                    }
                }
            }
        }

        File itens = new File(arquivoItens);
        if (itens.exists()) {
            try (Scanner entrada = new Scanner(itens, "UTF-8")) {
                while (entrada.hasNextLine()) {
                    String linha = entrada.nextLine().trim();
                    if (linha.isEmpty()) {
                        continue;
                    }
                    try {
                        String[] partes = linha.split(";", -1);
                        Personagem dono = fichario.buscarPorNomeExato(partes[0]);
                        if (dono == null) {
                            linhasComErro++;
                        } else {
                            String descricao = partes.length > 3 ? partes[3] : "";
                            dono.adicionarItem(new Item(partes[1], Integer.parseInt(partes[2]), descricao));
                        }
                    } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                        linhasComErro++;
                    }
                }
            }
        }
        return linhasComErro;
    }

    // Dados de exemplo usados na primeira execução
    public static void carregarExemplos(Fichario f) {
        criarExemplo(f, new Guerreiro("Arthas", Raca.HUMANO), 3, 4, 1, 3, 1);
        criarExemplo(f, new Mago("Merlin", Raca.HUMANO), 1, 1, 4, 1, 2);
        criarExemplo(f, new Atirador("Legolas", Raca.ELFO), 1, 2, 1, 1, 4);
        criarExemplo(f, new Assassino("Ezio", Raca.HUMANO), 1, 2, 1, 1, 4);
        criarExemplo(f, new Paladino("Uther", Raca.ANAO), 2, 3, 2, 3, 1);
        criarExemplo(f, new Mago("Gandalf", Raca.ELFO), 5, 1, 5, 2, 2);
        criarExemplo(f, new Guerreiro("Conan", Raca.DRACONATO), 2, 5, 0, 2, 2);
        criarExemplo(f, new Atirador("Robin", Raca.HUMANO), 1, 1, 2, 1, 3);
        criarExemplo(f, new Assassino("Altair", Raca.ELFO), 2, 2, 1, 1, 4);
        criarExemplo(f, new Paladino("Tyrion", Raca.ANAO), 1, 2, 3, 2, 1);

        f.buscarPorNomeExato("Arthas").adicionarItem(new Item("Frostmourne", 500, "Espada rúnica amaldiçoada que drena a alma dos inimigos."));
        f.buscarPorNomeExato("Merlin").adicionarItem(new Item("Cajado de Carvalho", 120, "Foco arcano entalhado à mão."));
        f.buscarPorNomeExato("Legolas").adicionarItem(new Item("Arco Élfico", 300, "Leve e preciso, feito de madeira de Lórien."));
        f.buscarPorNomeExato("Legolas").adicionarItem(new Item("Aljava", 40, "Comporta 20 flechas."));
        f.buscarPorNomeExato("Uther").adicionarItem(new Item("Martelo da Luz", 350, "Brilha na presença de mortos-vivos."));
        f.buscarPorNomeExato("Robin").adicionarItem(new Item("Capuz Verde", 25, "Ajuda a se esconder na floresta."));
    }

    private static void criarExemplo(Fichario f, Personagem p, int nivel, int forca, int inteligencia,
                                     int defesa, int destreza) {
        p.setNivel(nivel);
        p.setForca(forca);
        p.setInteligencia(inteligencia);
        p.setDefesa(defesa);
        p.setDestreza(destreza);
        p.adicionarAcoesIniciais();
        f.adicionar(p);
    }
}
