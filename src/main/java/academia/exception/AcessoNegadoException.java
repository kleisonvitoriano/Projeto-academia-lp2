package academia.exception;

/** Check-in recusado (matrícula inativa, plano fora da validade ou entrada repetida no dia). */
public class AcessoNegadoException extends AcademiaException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
