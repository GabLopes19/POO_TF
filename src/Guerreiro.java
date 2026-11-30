import java.util.ArrayList;
import java.util.List;

// Combatente especializado em força bruta.
public class Guerreiro extends Combatente {

    public Guerreiro(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public String getTipo() {
        return "Guerreiro";
    }

    @Override
    public List<Acao> criarAcoesIniciais() {
        List<Acao> lista = new ArrayList<>();
        lista.add(new Acao("Golpe Pesado", "1d10 + FOR", 0, "Acao corpo a corpo com toda a força."));
        lista.add(new Acao("Fúria", "+2 de dano", 2, "Por uma cena, os acoes causam dano extra."));
        return lista;
    }
}
