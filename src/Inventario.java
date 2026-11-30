import java.util.ArrayList;
import java.util.List;

// Itens carregados pelo personagem.
// A capacidade NÃO fica aqui: ela depende da Força e é calculada em
// Personagem.getCapacidadeInventario(). Quem adiciona itens é o Personagem.
public class Inventario {

    private List<Item> itens;

    public Inventario() {
        itens = new ArrayList<>();
    }

    // Só o Personagem (mesmo pacote) chama, depois de conferir a capacidade
    void adicionar(Item item) {
        itens.add(item);
    }

    public boolean removerItem(Item item) {
        return itens.remove(item);
    }

    // Cópia da lista: quem chama não consegue alterar a lista interna
    public List<Item> getItens() {
        return new ArrayList<>(itens);
    }

    public int getQuantidadeItens() {
        return itens.size();
    }

    public int getValorTotal() {
        return itens.stream()
                .mapToInt(Item::getValor)
                .sum();
    }
}
