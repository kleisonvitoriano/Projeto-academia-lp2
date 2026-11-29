package academia.exception;

/** Aula sem vaga disponível, ou aula alterada por outra operação (controle de versão). */
public class VagaIndisponivelException extends AcademiaException {
    public VagaIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
