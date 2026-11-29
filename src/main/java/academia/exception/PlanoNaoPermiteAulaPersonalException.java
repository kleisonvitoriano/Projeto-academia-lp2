package academia.exception;

/** O plano do aluno não dá direito a aula personal. */
public class PlanoNaoPermiteAulaPersonalException extends AcademiaException {
    public PlanoNaoPermiteAulaPersonalException(String mensagem) {
        super(mensagem);
    }
}
