package academia.model;

import academia.exception.ValidacaoException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Avaliação física de um aluno realizada por um instrutor. Possui validade de 90 dias. */
public class AvaliacaoFisica {
    private static final int DIAS_VALIDADE = 90;

    private int id;
    private Aluno aluno;
    private Instrutor instrutor;
    private LocalDate data;
    private double peso;
    private double altura;
    private double percentualGordura;

    public AvaliacaoFisica(int id, Aluno aluno, Instrutor instrutor, LocalDate data,
                           double peso, double altura, double percentualGordura) {
        if (aluno == null || instrutor == null || data == null) {
            throw new ValidacaoException("Aluno, instrutor e data da avaliação são obrigatórios.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new ValidacaoException("Data da avaliação física não pode ser futura.");
        }
        if (peso <= 0 || peso > 400) {
            throw new ValidacaoException("Peso inválido.");
        }
        if (altura <= 0.5 || altura > 2.6) {
            throw new ValidacaoException("Altura deve ser informada em metros (ex: 1.75).");
        }
        if (percentualGordura < 2 || percentualGordura > 70) {
            throw new ValidacaoException("Percentual de gordura deve estar entre 2% e 70%.");
        }
        this.id = id;
        this.aluno = aluno;
        this.instrutor = instrutor;
        this.data = data;
        this.peso = peso;
        this.altura = altura;
        this.percentualGordura = percentualGordura;
    }

    /** Regra de negócio: uma avaliação física permanece vigente por até 90 dias. */
    public boolean estaVigente() {
        return estaVigente(LocalDate.now());
    }

    public boolean estaVigente(LocalDate hoje) {
        if (hoje.isBefore(data)) {
            return false;
        }
        return ChronoUnit.DAYS.between(data, hoje) <= DIAS_VALIDADE;
    }

    public double calcularIMC() {
        return Math.round((peso / (altura * altura)) * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Instrutor getInstrutor() { return instrutor; }
    public LocalDate getData() { return data; }
    public double getPeso() { return peso; }
    public double getAltura() { return altura; }
    public double getPercentualGordura() { return percentualGordura; }
}
