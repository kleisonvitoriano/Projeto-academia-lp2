package academia.model;

import academia.enums.StatusReserva;
import academia.exception.PlanoNaoPermiteAulaPersonalException;
import academia.exception.ValidacaoException;
import academia.exception.VagaIndisponivelException;

import java.time.LocalDateTime;

/** Aula individual: um único aluno, e só para planos que permitem personal. */
public class AulaPersonal extends Aula {
    private int duracaoMinutos;

    public AulaPersonal(int id, Modalidade modalidade, Instrutor instrutor,
                        LocalDateTime dataHora, int duracaoMinutos) {
        super(id, modalidade, instrutor, dataHora);
        if (duracaoMinutos <= 0) {
            throw new ValidacaoException("Duração deve ser maior que zero.");
        }
        this.duracaoMinutos = duracaoMinutos;
    }

    private AulaPersonal(int id, Modalidade modalidade, Instrutor instrutor,
                         LocalDateTime dataHora, int duracaoMinutos, boolean validarDataFutura) {
        super(id, modalidade, instrutor, dataHora, validarDataFutura);
        if (duracaoMinutos <= 0) {
            throw new ValidacaoException("Duração deve ser maior que zero.");
        }
        this.duracaoMinutos = duracaoMinutos;
    }

    public static AulaPersonal restaurar(int id, Modalidade modalidade, Instrutor instrutor,
                                         LocalDateTime dataHora, int duracaoMinutos) {
        return new AulaPersonal(id, modalidade, instrutor, dataHora, duracaoMinutos, false);
    }

    public Reserva restaurarReserva(int id, Aluno aluno, LocalDateTime dataReserva, StatusReserva status) {
        Reserva r = new Reserva(id, aluno, this, dataReserva, status);
        registrar(r);
        return r;
    }

    public boolean estaDisponivel() {
        return reservasAtivas().isEmpty();
    }

    @Override
    public Reserva reservar(Aluno aluno, Matricula matricula) {
        validarElegibilidade(aluno, matricula);
        // Regra de negócio: plano diário não dá direito a aula personal.
        if (!matricula.getPlano().permiteAulaPersonal()) {
            throw new PlanoNaoPermiteAulaPersonalException(
                    "O plano " + matricula.getPlano().getNome() + " não permite aula personal.");
        }
        if (!estaDisponivel()) {
            throw new VagaIndisponivelException("Esta aula personal já está reservada.");
        }
        Reserva reserva = new Reserva(aluno, this, StatusReserva.CONFIRMADA);
        registrar(reserva);
        return reserva;
    }

    @Override
    public void cancelarReserva(Reserva reserva, LocalDateTime agora) {
        validarReservaDestaAula(reserva);
        reserva.cancelar(agora);
    }

    public int getDuracaoMinutos() { return duracaoMinutos; }
}
