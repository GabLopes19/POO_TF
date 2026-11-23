import java.util.ArrayList;
import java.util.List;

// Especialista em acoes à distância.
public class Atirador extends Especialista {

    public Atirador(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public String getTipo() {
        return "Atirador";
    }

    @Override
    public List<Acao> criarAcoesIniciais() {
        List<Acao> lista = new ArrayList<>();
        lista.add(new Acao("Disparo Certeiro", "1d8 + DES", 0, "Tiro à distância com arco ou besta."));
        lista.add(new Acao("Chuva de Flechas", "2d8", 4, "Atinge vários alvos próximos entre si."));
        return lista;
    }
}
