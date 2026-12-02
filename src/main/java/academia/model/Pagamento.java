package academia.model;

import academia.exception.PagamentoDuplicadoException;
import academia.exception.ValidacaoException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Mensalidade de um mês de uma matrícula. Só a Matricula cria e altera pagamentos
 * (construtor e registro de pagamento visíveis apenas no pacote).
 */
public class Pagamento {
    private static final double JUROS_POR_DIA = 0.002; // 0,2% do valor por dia de atraso
    private static int proximoId = 1;

    private final int id;
    private final Matricula matricula;
    private final YearMonth mesReferencia;
    private final double valor;
    private final LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private double jurosCobrados;

    Pagamento(Matricula matricula, YearMonth mesReferencia, double valor, LocalDate dataVencimento) {
        if (valor <= 0) {
            throw new ValidacaoException("Valor da mensalidade deve ser maior que zero.");
        }
        this.id = proximoId++;
        this.matricula = matricula;
        this.mesReferencia = mesReferencia;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
    }

    private Pagamento(int id, Matricula matricula, YearMonth mesReferencia, double valor,
                      LocalDate dataVencimento, LocalDate dataPagamento, double jurosCobrados) {
        this.id = id;
        if (id >= proximoId) {
            proximoId = id + 1;
        }
        this.matricula = matricula;
        this.mesReferencia = mesReferencia;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
        this.dataPagamento = dataPagamento;
        this.jurosCobrados = jurosCobrados;
    }

    static Pagamento restaurar(int id, Matricula matricula, YearMonth mesReferencia, double valor,
                               LocalDate dataVencimento, LocalDate dataPagamento, double jurosCobrados) {
        return new Pagamento(id, matricula, mesReferencia, valor, dataVencimento, dataPagamento, jurosCobrados);
    }

    public boolean estaPago() {
        return dataPagamento != null;
    }

    /** Dias de atraso em relação à data informada (0 se já foi pago ou ainda não venceu). */
    public long diasDeAtraso(LocalDate hoje) {
        if (estaPago()) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(dataVencimento, hoje));
    }

    public boolean estaAtrasado(LocalDate hoje) {
        return diasDeAtraso(hoje) > 0;
    }

    /** Regra de negócio: mensalidade atrasada gera juros proporcionais aos dias de atraso. */
    public double calcularJuros(LocalDate hoje) {
        if (estaPago()) {
            return jurosCobrados;
        }
        return arredondar(valor * JUROS_POR_DIA * diasDeAtraso(hoje));
    }

    public double calcularTotal(LocalDate hoje) {
        return arredondar(valor + calcularJuros(hoje));
    }

    /** Impede pagar duas vezes a mesma mensalidade (situação de risco: pagamento duplicado). */
    void registrarPagamento(LocalDate data) {
        if (data == null) {
            throw new ValidacaoException("Data do pagamento é obrigatória.");
        }
        if (estaPago()) {
            throw new PagamentoDuplicadoException(
                    "A mensalidade de " + mesReferencia + " já foi paga em " + dataPagamento + ".");
        }
        jurosCobrados = calcularJuros(data);
        dataPagamento = data;
    }

    private static double arredondar(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public Matricula getMatricula() { return matricula; }
    public YearMonth getMesReferencia() { return mesReferencia; }
    public double getValor() { return valor; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public double getJurosCobrados() { return jurosCobrados; }
}
