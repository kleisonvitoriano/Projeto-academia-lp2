package academia.service;

import academia.enums.Permissao;
import academia.enums.StatusReserva;
import academia.exception.EntidadeNaoEncontradaException;
import academia.exception.ValidacaoException;
import academia.model.Aluno;
import academia.model.Aula;
import academia.model.AulaColetiva;
import academia.model.AulaPersonal;
import academia.model.Instrutor;
import academia.model.Matricula;
import academia.model.Modalidade;
import academia.model.Reserva;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;

import java.time.LocalDateTime;
import java.util.List;

/** Gerencia criação de aulas (coletivas e personal), reservas e cancelamentos. */
public class AulaService {
    private final AcademiaRepository repo;
    private final Sessao sessao;

    public AulaService(AcademiaRepository repo, Sessao sessao) {
        this.repo = repo;
        this.sessao = sessao;
    }

    public AulaColetiva criarAulaColetiva(int modalidadeId, int instrutorId,
                                          LocalDateTime dataHora, int capacidadeMaxima) {
        sessao.exigirPermissao(Permissao.GERENCIAR_AULAS);
        Modalidade mod = repo.buscarModalidadePorId(modalidadeId);
        Instrutor inst = repo.buscarInstrutorPorId(instrutorId);
        AulaColetiva aula = new AulaColetiva(repo.proximoIdAula(), mod, inst, dataHora, capacidadeMaxima);
        repo.adicionarAula(aula);
        repo.salvarTudo();
        return aula;
    }

    public AulaPersonal criarAulaPersonal(int modalidadeId, int instrutorId,
                                          LocalDateTime dataHora, int duracaoMinutos) {
        sessao.exigirPermissao(Permissao.GERENCIAR_AULAS);
        Modalidade mod = repo.buscarModalidadePorId(modalidadeId);
        Instrutor inst = repo.buscarInstrutorPorId(instrutorId);
        AulaPersonal aula = new AulaPersonal(repo.proximoIdAula(), mod, inst, dataHora, duracaoMinutos);
        repo.adicionarAula(aula);
        repo.salvarTudo();
        return aula;
    }

    public List<Aula> listarAulas() {
        sessao.exigirAutenticado();
        return repo.getAulas();
    }

    public Aula buscarAula(int aulaId) {
        sessao.exigirAutenticado();
        return repo.buscarAulaPorId(aulaId);
    }

    public void removerAula(int aulaId) {
        sessao.exigirPermissao(Permissao.GERENCIAR_AULAS);
        Aula aula = repo.buscarAulaPorId(aulaId);
        boolean temAtivas = aula.getReservas().stream()
                .anyMatch(r -> r.getStatus() == StatusReserva.CONFIRMADA || r.getStatus() == StatusReserva.LISTA_ESPERA);
        if (temAtivas) {
            throw new ValidacaoException("Não é possível remover aula com reservas ativas.");
        }
        aula.getInstrutor().liberarHorario(aula.getDataHora());
        repo.removerAula(aula);
        repo.salvarTudo();
    }

    public Reserva reservarAula(int aulaId, int alunoId, int matriculaId) {
        sessao.exigirPermissao(Permissao.GERENCIAR_RESERVAS);
        Aula aula = repo.buscarAulaPorId(aulaId);
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        Matricula matricula = repo.buscarMatriculaPorId(matriculaId);

        // Atualiza inadimplência antes de decidir reserva
        matricula.atualizarSituacaoPorInadimplencia(aula.getDataHora().toLocalDate());

        Reserva reserva = aula.reservar(aluno, matricula);
        repo.salvarTudo();
        return reserva;
    }

    /** Reserva em aula coletiva validando a versão lida (lock otimista). */
    public Reserva reservarAulaColetivaComVersao(int aulaId, int alunoId, int matriculaId, int versaoLida) {
        sessao.exigirPermissao(Permissao.GERENCIAR_RESERVAS);
        Aula aula = repo.buscarAulaPorId(aulaId);
        if (!(aula instanceof AulaColetiva coletiva)) {
            throw new ValidacaoException("Controle de versão se aplica apenas a aulas coletivas.");
        }
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        Matricula matricula = repo.buscarMatriculaPorId(matriculaId);
        matricula.atualizarSituacaoPorInadimplencia(aula.getDataHora().toLocalDate());

        Reserva reserva = coletiva.reservar(aluno, matricula, versaoLida);
        repo.salvarTudo();
        return reserva;
    }

    public void cancelarReserva(int aulaId, int reservaId, LocalDateTime agora) {
        sessao.exigirPermissao(Permissao.GERENCIAR_RESERVAS);
        Aula aula = repo.buscarAulaPorId(aulaId);
        Reserva reserva = aula.getReservas().stream()
                .filter(r -> r.getId() == reservaId)
                .findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        "Reserva #" + reservaId + " não encontrada na aula #" + aulaId + "."));
        aula.cancelarReserva(reserva, agora);
        repo.salvarTudo();
    }
}
