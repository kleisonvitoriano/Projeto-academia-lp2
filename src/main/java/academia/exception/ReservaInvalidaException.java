package academia.exception;

/** Reserva duplicada, inexistente ou em estado que não permite a operação. */
public class ReservaInvalidaException extends AcademiaException {
    public ReservaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
