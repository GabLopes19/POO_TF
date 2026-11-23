import java.util.ArrayList;
import java.util.List;

// Combatente sagrado: ataca e protege.
public class Paladino extends Combatente {

    public Paladino(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public String getTipo() {
        return "Paladino";
    }

    @Override
    public List<Acao> criarAcoesIniciais() {
        List<Acao> lista = new ArrayList<>();
        lista.add(new Acao("Golpe Sagrado", "1d8 + FOR", 1, "Golpe abençoado, mais eficaz contra criaturas sombrias."));
        lista.add(new Acao("Cura Divina", "Cura 2d6", 3, "Restaura vida de um aliado ao toque."));
        return lista;
    }
}
