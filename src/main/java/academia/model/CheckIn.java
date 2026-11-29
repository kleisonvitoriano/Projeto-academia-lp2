package academia.model;

import java.time.LocalDateTime;

/** Registro de uma entrada na academia. Criado apenas por Matricula.registrarCheckIn(). */
public class CheckIn {
    private static int proximoId = 1;

    private final int id;
    private final Matricula matricula;
    private final LocalDateTime dataHora;

    CheckIn(Matricula matricula, LocalDateTime dataHora) {
        this.id = proximoId++;
        this.matricula = matricula;
        this.dataHora = dataHora;
    }

    public int getId() { return id; }
    public Matricula getMatricula() { return matricula; }
    public LocalDateTime getDataHora() { return dataHora; }
}
