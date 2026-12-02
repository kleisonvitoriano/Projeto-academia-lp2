package academia.service;

import academia.enums.Permissao;
import academia.enums.SituacaoMatricula;
import academia.exception.ValidacaoException;
import academia.model.Aluno;
import academia.model.CheckIn;
import academia.model.Matricula;
import academia.model.Pagamento;
import academia.model.Plano;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/** Gerencia o ciclo de vida das matrículas, cobranças, pagamentos e check-ins. */
public class MatriculaService {
    private final AcademiaRepository repo;
    private final Sessao sessao;

    public MatriculaService(AcademiaRepository repo, Sessao sessao) {
        this.repo = repo;
        this.sessao = sessao;
    }

    /** Regra de negócio: aluno não pode possuir duas matrículas ativas simultaneamente. */
    public Matricula criarMatricula(int alunoId, int planoId, LocalDate dataInicio) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MATRICULAS);
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        Plano plano = repo.buscarPlanoPorId(planoId);

        boolean jaTemAtiva = repo.getMatriculas().stream()
                .anyMatch(m -> m.getAluno() == aluno && m.getSituacao() == SituacaoMatricula.ATIVA);
        if (jaTemAtiva) {
            throw new ValidacaoException("Aluno já possui uma matrícula ATIVA.");
        }

        Matricula matricula = new Matricula(repo.proximoIdMatricula(), aluno, plano, dataInicio);
        repo.adicionarMatricula(matricula);
        repo.salvarTudo();
        return matricula;
    }

    public List<Matricula> listarMatriculas() {
        sessao.exigirAutenticado();
        return repo.getMatriculas();
    }

    public List<Matricula> listarMatriculasDoAluno(int alunoId) {
        sessao.exigirAutenticado();
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        return repo.getMatriculas().stream()
                .filter(m -> m.getAluno() == aluno)
                .collect(Collectors.toList());
    }

    public Matricula buscarMatricula(int id) {
        sessao.exigirAutenticado();
        return repo.buscarMatriculaPorId(id);
    }

    public void trancarMatricula(int matriculaId, LocalDate hoje) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MATRICULAS);
        Matricula m = repo.buscarMatriculaPorId(matriculaId);
        m.trancar(hoje);
        repo.salvarTudo();
    }

    public void reativarMatricula(int matriculaId) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MATRICULAS);
        Matricula m = repo.buscarMatriculaPorId(matriculaId);
        m.reativar();
        repo.salvarTudo();
    }

    public double cancelarMatricula(int matriculaId, LocalDate hoje) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MATRICULAS);
        Matricula m = repo.buscarMatriculaPorId(matriculaId);
        double multa = m.cancelarComMulta(hoje);
        repo.salvarTudo();
        return multa;
    }

    public Pagamento gerarMensalidade(int matriculaId, YearMonth mes) {
        sessao.exigirPermissao(Permissao.GERENCIAR_PAGAMENTOS);
        Matricula m = repo.buscarMatriculaPorId(matriculaId);
        Pagamento p = m.gerarMensalidade(mes);
        repo.salvarTudo();
        return p;
    }

    public Pagamento registrarPagamento(int matriculaId, YearMonth mes, LocalDate dataPagamento) {
        sessao.exigirPermissao(Permissao.GERENCIAR_PAGAMENTOS);
        Matricula m = repo.buscarMatriculaPorId(matriculaId);
        Pagamento p = m.registrarPagamento(mes, dataPagamento);
        repo.salvarTudo();
        return p;
    }

    public CheckIn registrarCheckIn(int matriculaId, LocalDateTime dataHora) {
        sessao.exigirPermissao(Permissao.REGISTRAR_CHECKIN);
        Matricula m = repo.buscarMatriculaPorId(matriculaId);
        CheckIn checkIn = m.registrarCheckIn(dataHora);
        repo.salvarTudo();
        return checkIn;
    }

    public void atualizarInadimplencias(LocalDate hoje) {
        sessao.exigirAutenticado();
        for (Matricula m : repo.getMatriculas()) {
            m.atualizarSituacaoPorInadimplencia(hoje);
        }
        repo.salvarTudo();
    }
}
