package academia.exception;

/** Aluno bloqueado para novas reservas por excesso de faltas. */
public class AlunoBloqueadoException extends AcademiaException {
    public AlunoBloqueadoException(String mensagem) {
        super(mensagem);
    }
}
