import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// Coleção que guarda todos os personagens e responde às consultas
// usando streams (programação funcional).
public class Fichario {

    public static final String[] TIPOS = {"Guerreiro", "Paladino", "Assassino", "Atirador", "Mago"};

    private List<Personagem> personagens;

    public Fichario() {
        personagens = new ArrayList<>();
    }

    // Cria um personagem a partir do nome do tipo (usado no cadastro e no arquivo)
    public static Personagem criarPersonagem(String tipo, String nome, Raca raca) {
        switch (tipo) {
            case "Mago":
                return new Mago(nome, raca);
            case "Guerreiro":
                return new Guerreiro(nome, raca);
            case "Atirador":
                return new Atirador(nome, raca);
            case "Assassino":
                return new Assassino(nome, raca);
            case "Paladino":
                return new Paladino(nome, raca);
            default:
                throw new IllegalArgumentException("Tipo desconhecido: " + tipo);
        }
    }

    // ---------- Gerenciamento ----------

    public void adicionar(Personagem p) {
        if (p == null) {
            throw new IllegalArgumentException("Personagem inválido.");
        }
        if (buscarPorNomeExato(p.getNome()) != null) {
            throw new IllegalArgumentException("Já existe um personagem chamado " + p.getNome() + ".");
        }
        personagens.add(p);
    }

    // Renomeia conferindo se o novo nome já está em uso por outro personagem
    public void renomear(Personagem p, String novoNome) {
        Personagem existente = buscarPorNomeExato(novoNome);
        if (existente != null && existente != p) {
            throw new IllegalArgumentException("Já existe um personagem chamado " + novoNome.trim() + ".");
        }
        p.setNome(novoNome);
    }

    public boolean remover(Personagem p) {
        return personagens.remove(p);
    }

    // Lista em ordem alfabética (usa o compareTo de Personagem)
    public List<Personagem> getTodos() {
        List<Personagem> copia = new ArrayList<>(personagens);
        Collections.sort(copia);
        return copia;
    }

    // ---------- Buscas ----------

    public Personagem buscarPorNomeExato(String nome) {
        return personagens.stream()
                .filter(p -> p.getNome().equalsIgnoreCase(nome.trim()))
                .findFirst()
                .orElse(null);
    }

    // Filtra por parte do nome e por tipo ("Todos" = sem filtro de tipo)
    public List<Personagem> buscar(String trechoNome, String tipo) {
        String trecho = trechoNome.trim().toLowerCase();
        return personagens.stream()
                .filter(p -> p.getNome().toLowerCase().contains(trecho))
                .filter(p -> tipo.equals("Todos") || p.getTipo().equals(tipo))
                .sorted()
                .collect(Collectors.toList());
    }

    // ---------- Estatísticas ----------

    public int contarTotal() {
        return personagens.size();
    }

    public long contarPorTipo(String tipo) {
        return personagens.stream()
                .filter(p -> p.getTipo().equals(tipo))
                .count();
    }

    public long contarPorRaca(Raca raca) {
        return personagens.stream()
                .filter(p -> p.getRaca() == raca)
                .count();
    }

    public int somarVidaMaxima() {
        return personagens.stream()
                .mapToInt(Personagem::getVidaMaxima)
                .sum();
    }

    public int somarValorInventarios() {
        return personagens.stream()
                .mapToInt(p -> p.getInventario().getValorTotal())
                .sum();
    }

    public double mediaNivel() {
        return personagens.stream()
                .mapToInt(Personagem::getNivel)
                .average()
                .orElse(0);
    }

    public double mediaForca() {
        return personagens.stream()
                .mapToInt(Personagem::getForca)
                .average()
                .orElse(0);
    }

    public int somarManaMaxima() {
        return personagens.stream()
                .mapToInt(Personagem::getManaMaxima)
                .sum();
    }

    public int contarAcoes() {
        return personagens.stream()
                .mapToInt(p -> p.getAcoes().size())
                .sum();
    }

    // Ranking dos N personagens com mais PV
    public List<Personagem> rankingVida(int quantidade) {
        return personagens.stream()
                .sorted(Comparator.comparingInt(Personagem::getVidaMaxima).reversed())
                .limit(quantidade)
                .collect(Collectors.toList());
    }
}
