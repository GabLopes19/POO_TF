// Classes de linha de frente (Guerreiro e Paladino).
// Inicia com 20 PV (+Força) e 6 Mana (+Inteligência); +4 PV e +2 Mana por nível.
public abstract class Combatente extends Personagem {

    protected Combatente(String nome, Raca raca) {
        super(nome, raca);
    }

    @Override
    public int getVidaInicial() {
        return 20;
    }

    @Override
    public int getManaInicial() {
        return 6;
    }

    @Override
    public int getVidaPorNivel() {
        return 4;
    }

    @Override
    public int getManaPorNivel() {
        return 2;
    }
}
