import java.util.ArrayList;
import java.util.List;

// Especialista em furtividade e golpes precisos.
public class Assassino extends Especialista {

    public Assassino(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public String getTipo() {
        return "Assassino";
    }

    @Override
    public List<Acao> criarAcoesIniciais() {
        List<Acao> lista = new ArrayList<>();
        lista.add(new Acao("Punhalada", "1d6 + DES", 0, "Acao rápido com adaga."));
        lista.add(new Acao("Golpe nas Sombras", "2d6 + DES", 3, "Dano extra contra alvos desprevenidos."));
        return lista;
    }
}
