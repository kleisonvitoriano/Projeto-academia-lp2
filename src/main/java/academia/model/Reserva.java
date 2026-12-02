package academia.model;

import academia.enums.StatusReserva;
import academia.exception.ReservaInvalidaException;

import java.time.LocalDateTime;

/**
 * Liga um aluno a uma aula. Só pode ser criada e alterada pela própria Aula
 * (construtor e métodos de mudança de estado são visíveis apenas no pacote).
 */
public class Reserva {
    private static final int HORAS_MINIMAS_PARA_CANCELAR = 2;
    private static int proximoId = 1;

    private final int id;
    private final Aluno aluno;
    private final Aula aula;
    private final LocalDateTime dataReserva;
    private StatusReserva status;

    Reserva(Aluno aluno, Aula aula, StatusReserva statusInicial) {
        this.id = proximoId++;
        this.aluno = aluno;
        this.aula = aula;
        this.dataReserva = LocalDateTime.now();
        this.status = statusInicial;
    }

    Reserva(int id, Aluno aluno, Aula aula, LocalDateTime dataReserva, StatusReserva status) {
        this.id = id;
        if (id >= proximoId) {
            proximoId = id + 1;
        }
        this.aluno = aluno;
        this.aula = aula;
        this.dataReserva = dataReserva;
        this.status = status;
    }

    boolean estaAtiva() {
        return status == StatusReserva.CONFIRMADA || status == StatusReserva.LISTA_ESPERA;
    }

    /** Lista de espera -> confirmada, quando abre uma vaga. */
    void promover() {
        if (status != StatusReserva.LISTA_ESPERA) {
            throw new ReservaInvalidaException("Só reservas da lista de espera podem ser promovidas.");
        }
        status = StatusReserva.CONFIRMADA;
    }

    /**
     * Regra de negócio: cancelar com menos de 2h de antecedência conta como falta;
     * cancelar antes disso (ou sair da lista de espera) não tem penalidade.
     */
    void cancelar(LocalDateTime agora) {
        if (!estaAtiva()) {
            throw new ReservaInvalidaException("Reserva já foi cancelada ou encerrada.");
        }
        boolean tardio = agora.isAfter(aula.getDataHora().minusHours(HORAS_MINIMAS_PARA_CANCELAR));
        if (status == StatusReserva.CONFIRMADA && tardio) {
            status = StatusReserva.FALTA;
            aluno.registrarFalta();
        } else {
            status = StatusReserva.CANCELADA;
        }
    }

    public int getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Aula getAula() { return aula; }
    public LocalDateTime getDataReserva() { return dataReserva; }
    public StatusReserva getStatus() { return status; }
}
