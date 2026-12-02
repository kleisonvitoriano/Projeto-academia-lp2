package academia.model;

import academia.exception.ValidacaoException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ficha de treino elaborada por um instrutor para um aluno (composição 1..* com Exercicio). */
public class FichaTreino {
    private int id;
    private Aluno aluno;
    private Instrutor instrutor;
    private LocalDate dataCriacao;
    private boolean ativa;
    private final List<Exercicio> exercicios = new ArrayList<>();

    public FichaTreino(int id, Aluno aluno, Instrutor instrutor, LocalDate dataCriacao) {
        if (aluno == null || instrutor == null || dataCriacao == null) {
            throw new ValidacaoException("Aluno, instrutor e data de criação são obrigatórios.");
        }
        this.id = id;
        this.aluno = aluno;
        this.instrutor = instrutor;
        this.dataCriacao = dataCriacao;
        this.ativa = true;
    }

    public static FichaTreino restaurar(int id, Aluno aluno, Instrutor instrutor,
                                        LocalDate dataCriacao, boolean ativa) {
        FichaTreino ficha = new FichaTreino(id, aluno, instrutor, dataCriacao);
        ficha.ativa = ativa;
        return ficha;
    }

    /** Adiciona um exercício à ficha ativa, evitando duplicidade pelo mesmo nome. */
    public void adicionarExercicio(Exercicio exercicio) {
        if (exercicio == null) {
            throw new ValidacaoException("Exercício é obrigatório.");
        }
        if (!ativa) {
            throw new ValidacaoException("Não é possível alterar uma ficha de treino inativa.");
        }
        boolean duplicado = exercicios.stream()
                .anyMatch(e -> e.getNome().equalsIgnoreCase(exercicio.getNome()));
        if (duplicado) {
            throw new ValidacaoException("O exercício '" + exercicio.getNome() + "' já está nesta ficha.");
        }
        exercicios.add(exercicio);
    }

    public void restaurarExercicio(Exercicio exercicio) {
        exercicios.add(exercicio);
    }

    public void desativar() {
        this.ativa = false;
    }

    public boolean possuiEquipamentoEmManutencao() {
        return exercicios.stream()
                .anyMatch(e -> e.getEquipamento() != null && e.getEquipamento().isEmManutencao());
    }

    public int getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Instrutor getInstrutor() { return instrutor; }
    public LocalDate getDataCriacao() { return dataCriacao; }
    public boolean isAtiva() { return ativa; }
    public List<Exercicio> getExercicios() { return Collections.unmodifiableList(exercicios); }
}
