package academia.exception;

/** Operação exige matrícula ativa. */
public class MatriculaInativaException extends AcademiaException {
    public MatriculaInativaException(String mensagem) {
        super(mensagem);
    }
}
