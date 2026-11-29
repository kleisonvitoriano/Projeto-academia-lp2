package academia.exception;

/** Mensalidade já gerada para o mês, ou pagamento já registrado. */
public class PagamentoDuplicadoException extends AcademiaException {
    public PagamentoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
