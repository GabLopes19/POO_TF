// Raças disponíveis (informação descritiva da ficha).
public enum Raca {
    HUMANO,
    ANAO,
    ELFO,
    DRACONATO;

    // Nome para mostrar na tela (o arquivo continua usando name(), ex.: ANAO)
    @Override
    public String toString() {
        switch (this) {
            case ANAO:
                return "Anão";
            case ELFO:
                return "Elfo";
            case DRACONATO:
                return "Draconato";
            default:
                return "Humano";
        }
    }
}
