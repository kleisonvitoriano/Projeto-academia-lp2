package academia.exception;

/** Não existe mensalidade gerada para o mês informado. */
public class PagamentoNaoEncontradoException extends AcademiaException {
    public PagamentoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
