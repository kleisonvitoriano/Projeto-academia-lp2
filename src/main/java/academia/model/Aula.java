package academia.model;

import academia.exception.AlunoBloqueadoException;
import academia.exception.MatriculaInativaException;
import academia.exception.ReservaInvalidaException;
import academia.exception.ValidacaoException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Classe-mãe das aulas. Cada tipo define como reservar e cancelar (polimorfismo). */
public abstract class Aula {
    private int id;
    private Modalidade modalidade;
    private Instrutor instrutor;
    private LocalDateTime dataHora;
    private final List<Reserva> reservas = new ArrayList<>();

    protected Aula(int id, Modalidade modalidade, Instrutor instrutor, LocalDateTime dataHora) {
        this(id, modalidade, instrutor, dataHora, true);
    }

    protected Aula(int id, Modalidade modalidade, Instrutor instrutor,
                   LocalDateTime dataHora, boolean validarDataFutura) {
        if (modalidade == null || instrutor == null || dataHora == null) {
            throw new ValidacaoException("Modalidade, instrutor e data/hora são obrigatórios.");
        }
        if (validarDataFutura && dataHora.isBefore(LocalDateTime.now())) {
            throw new ValidacaoException("Não é possível criar aula no passado.");
        }
        // Regra de negócio: instrutor não pode ter duas aulas no mesmo horário.
        instrutor.reservarHorario(dataHora);
        this.id = id;
        this.modalidade = modalidade;
        this.instrutor = instrutor;
        this.dataHora = dataHora;
    }

    public abstract Reserva reservar(Aluno aluno, Matricula matricula);

    public abstract void cancelarReserva(Reserva reserva, LocalDateTime agora);

    /** Regras comuns a qualquer tipo de aula para o aluno poder reservar. */
    protected final void validarElegibilidade(Aluno aluno, Matricula matricula) {
        if (aluno == null || matricula == null) {
            throw new ValidacaoException("Aluno e matrícula são obrigatórios.");
        }
        if (matricula.getAluno() != aluno) {
            throw new ValidacaoException("A matrícula informada não pertence a este aluno.");
        }
        if (!matricula.podeFazerCheckIn()) {
            throw new MatriculaInativaException(
                    "Matrícula " + matricula.getSituacao() + " não permite reservar aulas.");
        }
        if (aluno.estaBloqueado()) {
            throw new AlunoBloqueadoException(
                    "Aluno bloqueado para reservas até " + aluno.getBloqueadoAte() + ".");
        }
        if (reservasAtivas().stream().anyMatch(r -> r.getAluno() == aluno)) {
            throw new ReservaInvalidaException("Aluno já possui reserva nesta aula.");
        }
    }

    protected final void validarReservaDestaAula(Reserva reserva) {
        if (reserva == null || !reservas.contains(reserva)) {
            throw new ReservaInvalidaException("Reserva não pertence a esta aula.");
        }
    }

    protected final void registrar(Reserva reserva) {
        reservas.add(reserva);
    }

    protected final List<Reserva> reservasAtivas() {
        List<Reserva> ativas = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.estaAtiva()) {
                ativas.add(r);
            }
        }
        return ativas;
    }

    public int getId() { return id; }
    public Modalidade getModalidade() { return modalidade; }
    public Instrutor getInstrutor() { return instrutor; }
    public LocalDateTime getDataHora() { return dataHora; }
    public List<Reserva> getReservas() { return Collections.unmodifiableList(reservas); }
}
