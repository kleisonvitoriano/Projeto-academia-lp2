package academia.model;

import academia.exception.ValidacaoException;

import java.time.LocalDate;
import java.time.YearMonth;

public class PlanoDiario extends Plano {
    private LocalDate dataValidade;

    public PlanoDiario(int id, String nome, double valorDiaria, LocalDate dataValidade) {
        super(id, nome, valorDiaria);
        if (dataValidade == null) {
            throw new ValidacaoException("Data de validade é obrigatória.");
        }
        this.dataValidade = dataValidade;
    }

    @Override
    public double calcularMensalidade() {
        return getValorBase(); // cobra apenas a diária
    }

    /** Plano diário não dá direito a aula personal. */
    @Override
    public boolean permiteAulaPersonal() {
        return false;
    }

    @Override
    public double calcularMultaCancelamento(LocalDate dataInicio, LocalDate dataCancelamento) {
        return 0.0;
    }

    public boolean estaValidoEm(LocalDate data) {
        return data.equals(dataValidade);
    }

    /** Plano diário só dá acesso na data de validade. */
    @Override
    public boolean permiteAcessoEm(LocalDate data) {
        return estaValidoEm(data);
    }

    /** Plano diário vence na própria data de validade da diária. */
    @Override
    public LocalDate calcularDataVencimento(YearMonth mes, LocalDate dataInicio) {
        return dataValidade;
    }

    public LocalDate getDataValidade() { return dataValidade; }
}
