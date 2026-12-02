package academia.model;

import academia.enums.StatusReserva;
import academia.exception.ValidacaoException;
import academia.exception.VagaIndisponivelException;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;

/** Aula com várias vagas e lista de espera. */
public class AulaColetiva extends Aula {
    private int capacidadeMaxima;
    private int versao;
    private final Deque<Reserva> listaEspera = new ArrayDeque<>();

    public AulaColetiva(int id, Modalidade modalidade, Instrutor instrutor,
                        LocalDateTime dataHora, int capacidadeMaxima) {
        super(id, modalidade, instrutor, dataHora);
        if (capacidadeMaxima <= 0) {
            throw new ValidacaoException("Capacidade máxima deve ser maior que zero.");
        }
        this.capacidadeMaxima = capacidadeMaxima;
    }

    private AulaColetiva(int id, Modalidade modalidade, Instrutor instrutor,
                         LocalDateTime dataHora, int capacidadeMaxima, int versao) {
        super(id, modalidade, instrutor, dataHora, false);
        if (capacidadeMaxima <= 0) {
            throw new ValidacaoException("Capacidade máxima deve ser maior que zero.");
        }
        this.capacidadeMaxima = capacidadeMaxima;
        this.versao = versao;
    }

    public static AulaColetiva restaurar(int id, Modalidade modalidade, Instrutor instrutor,
                                         LocalDateTime dataHora, int capacidadeMaxima, int versao) {
        return new AulaColetiva(id, modalidade, instrutor, dataHora, capacidadeMaxima, versao);
    }

    public Reserva restaurarReserva(int id, Aluno aluno, LocalDateTime dataReserva, StatusReserva status) {
        Reserva r = new Reserva(id, aluno, this, dataReserva, status);
        registrar(r);
        if (status == StatusReserva.LISTA_ESPERA) {
            listaEspera.addLast(r);
        }
        return r;
    }

    public int vagasDisponiveis() {
        long confirmadas = reservasAtivas().stream()
                .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA)
                .count();
        return capacidadeMaxima - (int) confirmadas;
    }

    /** Regra de negócio: com vaga, confirma; sem vaga, entra na lista de espera. */
    @Override
    public Reserva reservar(Aluno aluno, Matricula matricula) {
        validarElegibilidade(aluno, matricula);
        Reserva reserva;
        if (vagasDisponiveis() > 0) {
            reserva = new Reserva(aluno, this, StatusReserva.CONFIRMADA);
        } else {
            reserva = new Reserva(aluno, this, StatusReserva.LISTA_ESPERA);
            listaEspera.addLast(reserva);
        }
        registrar(reserva);
        versao++;
        return reserva;
    }

    /**
     * Controle de versão (lock otimista): quem leu a aula com a versão X só consegue
     * reservar se ninguém a alterou desde então. Mitiga a corrida pela última vaga.
     */
    public Reserva reservar(Aluno aluno, Matricula matricula, int versaoLida) {
        if (versaoLida != versao) {
            throw new VagaIndisponivelException(
                    "A aula foi alterada por outra operação. Consulte as vagas e tente novamente.");
        }
        return reservar(aluno, matricula);
    }

    /** Ao cancelar uma vaga confirmada, o primeiro da lista de espera é promovido. */
    @Override
    public void cancelarReserva(Reserva reserva, LocalDateTime agora) {
        validarReservaDestaAula(reserva);
        boolean estavaConfirmada = reserva.getStatus() == StatusReserva.CONFIRMADA;
        reserva.cancelar(agora);
        listaEspera.remove(reserva);
        if (estavaConfirmada) {
            promoverProximoDaFila();
        }
        versao++;
    }

    private void promoverProximoDaFila() {
        Reserva proxima = listaEspera.pollFirst();
        if (proxima != null && vagasDisponiveis() > 0) {
            proxima.promover();
        }
    }

    public int getCapacidadeMaxima() { return capacidadeMaxima; }
    public int getVersao() { return versao; }
    public int tamanhoListaEspera() { return listaEspera.size(); }
}
