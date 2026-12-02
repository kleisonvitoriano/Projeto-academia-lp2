package academia.model;

import academia.enums.SituacaoMatricula;
import academia.exception.AcessoNegadoException;
import academia.exception.MatriculaInativaException;
import academia.exception.PagamentoDuplicadoException;
import academia.exception.PagamentoNaoEncontradoException;
import academia.exception.TransicaoEstadoInvalidaException;
import academia.exception.TrancamentoNaoPermitidoException;
import academia.exception.ValidacaoException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Vínculo entre um aluno e um plano. Possui estado dinâmico (SituacaoMatricula). */
public class Matricula {
    private static final int DIAS_DE_ATRASO_PARA_VENCER = 30;

    private int id;
    private Aluno aluno;
    private Plano plano;
    private LocalDate dataInicio;
    private LocalDate dataUltimoTrancamento;
    private SituacaoMatricula situacao;
    private final List<Pagamento> pagamentos = new ArrayList<>();
    private final List<CheckIn> checkIns = new ArrayList<>();

    public Matricula(int id, Aluno aluno, Plano plano, LocalDate dataInicio) {
        if (aluno == null || plano == null || dataInicio == null) {
            throw new ValidacaoException("Aluno, plano e data de início são obrigatórios.");
        }
        this.id = id;
        this.aluno = aluno;
        this.plano = plano;
        this.dataInicio = dataInicio;
        this.situacao = SituacaoMatricula.ATIVA;
    }

    /** Restaura uma matrícula a partir da persistência em arquivo. */
    public static Matricula restaurar(int id, Aluno aluno, Plano plano, LocalDate dataInicio,
                                      LocalDate dataUltimoTrancamento, SituacaoMatricula situacao) {
        Matricula m = new Matricula(id, aluno, plano, dataInicio);
        m.dataUltimoTrancamento = dataUltimoTrancamento;
        m.situacao = situacao;
        return m;
    }

    public Pagamento restaurarPagamento(int id, YearMonth mesReferencia, double valor,
                                        LocalDate dataVencimento, LocalDate dataPagamento,
                                        double jurosCobrados) {
        Pagamento p = Pagamento.restaurar(id, this, mesReferencia, valor, dataVencimento, dataPagamento, jurosCobrados);
        pagamentos.add(p);
        return p;
    }

    public CheckIn restaurarCheckIn(int id, LocalDateTime dataHora) {
        CheckIn c = CheckIn.restaurar(id, this, dataHora);
        checkIns.add(c);
        return c;
    }

    // ---------- transições de estado ----------

    /** Regra de negócio: no máximo 1 trancamento a cada 12 meses. */
    public void trancar(LocalDate hoje) {
        if (dataUltimoTrancamento != null
                && ChronoUnit.MONTHS.between(dataUltimoTrancamento, hoje) < 12) {
            throw new TrancamentoNaoPermitidoException(
                    "Matrícula já foi trancada nos últimos 12 meses.");
        }
        transicionar(SituacaoMatricula.TRANCADA);
        dataUltimoTrancamento = hoje;
    }

    public void reativar() {
        transicionar(SituacaoMatricula.ATIVA);
    }

    public void vencer() {
        transicionar(SituacaoMatricula.VENCIDA);
    }

    public void cancelar() {
        transicionar(SituacaoMatricula.CANCELADA);
    }

    /** Cancela a matrícula e devolve a multa calculada pelo plano (polimorfismo). */
    public double cancelarComMulta(LocalDate hoje) {
        double multa = plano.calcularMultaCancelamento(dataInicio, hoje);
        cancelar();
        return multa;
    }

    /** Regra de negócio: só matrícula ativa permite entrar na academia. */
    public boolean podeFazerCheckIn() {
        return situacao == SituacaoMatricula.ATIVA;
    }

    private void transicionar(SituacaoMatricula destino) {
        if (!situacao.permiteTransicaoPara(destino)) {
            throw new TransicaoEstadoInvalidaException(
                    "Não é possível ir de " + situacao + " para " + destino + ".");
        }
        situacao = destino;
    }

    // ---------- pagamentos ----------

    /** Gera a mensalidade do mês. Não permite duas mensalidades para o mesmo mês. */
    public Pagamento gerarMensalidade(YearMonth mes) {
        if (situacao == SituacaoMatricula.CANCELADA) {
            throw new MatriculaInativaException("Matrícula cancelada não gera mensalidade.");
        }
        if (buscarPagamento(mes) != null) {
            throw new PagamentoDuplicadoException("Já existe mensalidade para " + mes + ".");
        }
        LocalDate dataVencimento = plano.calcularDataVencimento(mes, dataInicio);
        Pagamento pagamento = new Pagamento(this, mes, plano.calcularMensalidade(), dataVencimento);
        pagamentos.add(pagamento);
        return pagamento;
    }

    /** Registra o pagamento; se a matrícula estava VENCIDA e não há mais atraso crítico, reativa. */
    public Pagamento registrarPagamento(YearMonth mes, LocalDate dataPagamento) {
        Pagamento pagamento = buscarPagamento(mes);
        if (pagamento == null) {
            throw new PagamentoNaoEncontradoException("Não há mensalidade gerada para " + mes + ".");
        }
        pagamento.registrarPagamento(dataPagamento);
        if (situacao == SituacaoMatricula.VENCIDA && !temAtrasoCritico(dataPagamento)) {
            reativar();
        }
        return pagamento;
    }

    /** Regra de negócio: mais de 30 dias de atraso passa a matrícula ativa para VENCIDA. */
    public void atualizarSituacaoPorInadimplencia(LocalDate hoje) {
        if (situacao == SituacaoMatricula.ATIVA && temAtrasoCritico(hoje)) {
            vencer();
        }
    }

    private boolean temAtrasoCritico(LocalDate data) {
        return pagamentos.stream().anyMatch(p -> p.diasDeAtraso(data) > DIAS_DE_ATRASO_PARA_VENCER);
    }

    public Pagamento buscarPagamento(YearMonth mes) {
        for (Pagamento p : pagamentos) {
            if (p.getMesReferencia().equals(mes)) {
                return p;
            }
        }
        return null;
    }

    // ---------- check-in ----------

    /**
     * Registra a entrada na academia. Antes de validar, atualiza a situação pela
     * inadimplência, para não decidir com o estado da matrícula desatualizado.
     */
    public CheckIn registrarCheckIn(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new ValidacaoException("Data e hora do check-in são obrigatórias.");
        }
        LocalDate dia = dataHora.toLocalDate();
        atualizarSituacaoPorInadimplencia(dia);
        if (!podeFazerCheckIn()) {
            throw new AcessoNegadoException("Matrícula " + situacao + ": acesso negado.");
        }
        if (!plano.permiteAcessoEm(dia)) {
            throw new AcessoNegadoException("O plano " + plano.getNome() + " não vale para " + dia + ".");
        }
        if (checkIns.stream().anyMatch(c -> c.getDataHora().toLocalDate().equals(dia))) {
            throw new AcessoNegadoException("Já existe check-in desta matrícula em " + dia + ".");
        }
        CheckIn checkIn = new CheckIn(this, dataHora);
        checkIns.add(checkIn);
        aluno.registrarPresenca();
        return checkIn;
    }

    public int getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Plano getPlano() { return plano; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataUltimoTrancamento() { return dataUltimoTrancamento; }
    public SituacaoMatricula getSituacao() { return situacao; }
    public List<Pagamento> getPagamentos() { return Collections.unmodifiableList(pagamentos); }
    public List<CheckIn> getCheckIns() { return Collections.unmodifiableList(checkIns); }
}
