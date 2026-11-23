// Exceção própria para nível fora do permitido (1 a Personagem.NIVEL_MAXIMO).
// Herda de IllegalArgumentException, então os blocos que já tratam
// valores inválidos também a capturam.
public class NivelInvalidoException extends IllegalArgumentException {

    private int nivelInformado;

    public NivelInvalidoException(int nivelInformado) {
        super(nivelInformado > Personagem.NIVEL_MAXIMO
                ? "O nível máximo é " + Personagem.NIVEL_MAXIMO + ". Não é possível usar o nível " + nivelInformado + "."
                : "O nível mínimo é 1. Não é possível usar o nível " + nivelInformado + ".");
        this.nivelInformado = nivelInformado;
    }

    public int getNivelInformado() {
        return nivelInformado;
    }
}
