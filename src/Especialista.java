// Classes ágeis (Assassino e Atirador).
// Inicia com 16 PV (+Força) e 8 Mana (+Inteligência); +3 PV e +3 Mana por nível.
public abstract class Especialista extends Personagem {

    protected Especialista(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public int getVidaInicial() {
        return 16;
    }

    @Override
    public int getManaInicial() {
        return 8;
    }

    @Override
    public int getVidaPorNivel() {
        return 3;
    }

    @Override
    public int getManaPorNivel() {
        return 3;
    }
}
