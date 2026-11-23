import java.util.ArrayList;
import java.util.List;

// Mago: inicia com 12 PV (+Força) e 10 Mana (+Inteligência); +2 PV e +4 Mana por nível.
public class Mago extends Personagem {

    public Mago(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public String getTipo() {
        return "Mago";
    }

    @Override
    public int getVidaInicial() {
        return 12;
    }

    @Override
    public int getManaInicial() {
        return 10;
    }

    @Override
    public int getVidaPorNivel() {
        return 2;
    }

    @Override
    public int getManaPorNivel() {
        return 4;
    }

    @Override
    public List<Acao> criarAcoesIniciais() {
        List<Acao> lista = new ArrayList<>();
        lista.add(new Acao("Bola de Fogo", "3d6", 3, "Explosão de chamas que atinge uma área pequena."));
        lista.add(new Acao("Escudo Arcano", "—", 2, "Barreira mágica que absorve parte do próximo golpe."));
        return lista;
    }
}
