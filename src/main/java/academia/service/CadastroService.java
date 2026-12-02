package academia.service;

import academia.enums.Permissao;
import academia.enums.SituacaoMatricula;
import academia.enums.StatusReserva;
import academia.exception.ValidacaoException;
import academia.model.Aluno;
import academia.model.Equipamento;
import academia.model.Instrutor;
import academia.model.Modalidade;
import academia.model.Plano;
import academia.model.PlanoAnual;
import academia.model.PlanoDiario;
import academia.model.PlanoMensal;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;

import java.time.LocalDate;
import java.util.List;

/** CRUD completo de Alunos, Instrutores, Planos, Modalidades e Equipamentos. */
public class CadastroService {
    private final AcademiaRepository repo;
    private final Sessao sessao;

    public CadastroService(AcademiaRepository repo, Sessao sessao) {
        this.repo = repo;
        this.sessao = sessao;
    }

    // ---------- Alunos ----------

    public Aluno cadastrarAluno(String nome, String cpf, LocalDate dataNascimento,
                                String objetivo, String nomeResponsavel) {
        sessao.exigirPermissao(Permissao.GERENCIAR_ALUNOS);
        if (repo.getAlunos().stream().anyMatch(a -> a.getCpf().equals(cpf))) {
            throw new ValidacaoException("Já existe aluno cadastrado com o CPF " + cpf + ".");
        }
        Aluno aluno = new Aluno(repo.proximoIdAluno(), nome, cpf, dataNascimento, objetivo, nomeResponsavel);
        repo.adicionarAluno(aluno);
        repo.salvarTudo();
        return aluno;
    }

    public List<Aluno> listarAlunos() {
        sessao.exigirAutenticado();
        return repo.getAlunos();
    }

    public Aluno buscarAluno(int id) {
        sessao.exigirAutenticado();
        return repo.buscarAlunoPorId(id);
    }

    public Aluno atualizarAluno(int id, String novoNome, String novoObjetivo, String novoResponsavel) {
        sessao.exigirPermissao(Permissao.GERENCIAR_ALUNOS);
        Aluno aluno = repo.buscarAlunoPorId(id);
        if (novoNome != null && !novoNome.isBlank()) {
            aluno.setNome(novoNome);
        }
        if (novoObjetivo != null) {
            aluno.setObjetivo(novoObjetivo);
        }
        if (novoResponsavel != null) {
            aluno.setNomeResponsavel(novoResponsavel);
        }
        repo.salvarTudo();
        return aluno;
    }

    public void removerAluno(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_ALUNOS);
        Aluno aluno = repo.buscarAlunoPorId(id);
        boolean temMatriculaAtiva = repo.getMatriculas().stream()
                .anyMatch(m -> m.getAluno() == aluno && m.getSituacao() != SituacaoMatricula.CANCELADA);
        if (temMatriculaAtiva) {
            throw new ValidacaoException("Não é possível remover aluno com matrícula não cancelada.");
        }
        boolean temReservaAtiva = repo.getAulas().stream()
                .flatMap(a -> a.getReservas().stream())
                .anyMatch(r -> r.getAluno() == aluno
                        && (r.getStatus() == StatusReserva.CONFIRMADA || r.getStatus() == StatusReserva.LISTA_ESPERA));
        if (temReservaAtiva) {
            throw new ValidacaoException("Não é possível remover aluno com reservas ativas.");
        }
        repo.removerAluno(aluno);
        repo.salvarTudo();
    }

    // ---------- Instrutores ----------

    public Instrutor cadastrarInstrutor(String nome, String cpf, LocalDate dataNascimento,
                                        String cref, String especialidade) {
        sessao.exigirPermissao(Permissao.GERENCIAR_INSTRUTORES);
        if (repo.getInstrutores().stream().anyMatch(i -> i.getCpf().equals(cpf))) {
            throw new ValidacaoException("Já existe instrutor cadastrado com o CPF " + cpf + ".");
        }
        Instrutor instrutor = new Instrutor(repo.proximoIdInstrutor(), nome, cpf, dataNascimento, cref, especialidade);
        repo.adicionarInstrutor(instrutor);
        repo.salvarTudo();
        return instrutor;
    }

    public List<Instrutor> listarInstrutores() {
        sessao.exigirAutenticado();
        return repo.getInstrutores();
    }

    public Instrutor atualizarInstrutor(int id, String novoNome, String novaEspecialidade) {
        sessao.exigirPermissao(Permissao.GERENCIAR_INSTRUTORES);
        Instrutor instrutor = repo.buscarInstrutorPorId(id);
        if (novoNome != null && !novoNome.isBlank()) {
            instrutor.setNome(novoNome);
        }
        if (novaEspecialidade != null) {
            instrutor.setEspecialidade(novaEspecialidade);
        }
        repo.salvarTudo();
        return instrutor;
    }

    public void removerInstrutor(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_INSTRUTORES);
        Instrutor instrutor = repo.buscarInstrutorPorId(id);
        boolean vinculadoAula = repo.getAulas().stream().anyMatch(a -> a.getInstrutor() == instrutor);
        if (vinculadoAula) {
            throw new ValidacaoException("Não é possível remover instrutor vinculado a aulas.");
        }
        boolean vinculadoUsuario = repo.getUsuarios().stream().anyMatch(u -> u.getInstrutor() == instrutor);
        if (vinculadoUsuario) {
            throw new ValidacaoException("Não é possível remover instrutor vinculado a um usuário do sistema.");
        }
        repo.removerInstrutor(instrutor);
        repo.salvarTudo();
    }

    // ---------- Planos ----------

    public PlanoMensal cadastrarPlanoMensal(String nome, double valorBase, int diaVencimento) {
        sessao.exigirPermissao(Permissao.GERENCIAR_PLANOS);
        PlanoMensal plano = new PlanoMensal(repo.proximoIdPlano(), nome, valorBase, diaVencimento);
        repo.adicionarPlano(plano);
        repo.salvarTudo();
        return plano;
    }

    public PlanoAnual cadastrarPlanoAnual(String nome, double valorBase, int mesesFidelidade, double percentualMulta) {
        sessao.exigirPermissao(Permissao.GERENCIAR_PLANOS);
        PlanoAnual plano = new PlanoAnual(repo.proximoIdPlano(), nome, valorBase, mesesFidelidade, percentualMulta);
        repo.adicionarPlano(plano);
        repo.salvarTudo();
        return plano;
    }

    public PlanoDiario cadastrarPlanoDiario(String nome, double valorDiaria, LocalDate dataValidade) {
        sessao.exigirPermissao(Permissao.GERENCIAR_PLANOS);
        PlanoDiario plano = new PlanoDiario(repo.proximoIdPlano(), nome, valorDiaria, dataValidade);
        repo.adicionarPlano(plano);
        repo.salvarTudo();
        return plano;
    }

    public List<Plano> listarPlanos() {
        sessao.exigirAutenticado();
        return repo.getPlanos();
    }

    public void removerPlano(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_PLANOS);
        Plano plano = repo.buscarPlanoPorId(id);
        boolean emUso = repo.getMatriculas().stream().anyMatch(m -> m.getPlano() == plano);
        if (emUso) {
            throw new ValidacaoException("Não é possível remover plano vinculado a matrículas.");
        }
        repo.removerPlano(plano);
        repo.salvarTudo();
    }

    // ---------- Modalidades ----------

    public Modalidade cadastrarModalidade(String nome, String descricao) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MODALIDADES);
        Modalidade modalidade = new Modalidade(repo.proximoIdModalidade(), nome, descricao);
        repo.adicionarModalidade(modalidade);
        repo.salvarTudo();
        return modalidade;
    }

    public List<Modalidade> listarModalidades() {
        sessao.exigirAutenticado();
        return repo.getModalidades();
    }

    public Modalidade atualizarModalidade(int id, String novoNome, String novaDescricao) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MODALIDADES);
        Modalidade mod = repo.buscarModalidadePorId(id);
        if (novoNome != null && !novoNome.isBlank()) {
            mod.setNome(novoNome);
        }
        if (novaDescricao != null) {
            mod.setDescricao(novaDescricao);
        }
        repo.salvarTudo();
        return mod;
    }

    public void removerModalidade(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_MODALIDADES);
        Modalidade mod = repo.buscarModalidadePorId(id);
        boolean emUso = repo.getAulas().stream().anyMatch(a -> a.getModalidade() == mod);
        if (emUso) {
            throw new ValidacaoException("Não é possível remover modalidade vinculada a aulas.");
        }
        repo.removerModalidade(mod);
        repo.salvarTudo();
    }

    // ---------- Equipamentos ----------

    public Equipamento cadastrarEquipamento(String nome) {
        sessao.exigirPermissao(Permissao.GERENCIAR_EQUIPAMENTOS);
        Equipamento eq = new Equipamento(repo.proximoIdEquipamento(), nome);
        repo.adicionarEquipamento(eq);
        repo.salvarTudo();
        return eq;
    }

    public List<Equipamento> listarEquipamentos() {
        sessao.exigirAutenticado();
        return repo.getEquipamentos();
    }

    public Equipamento atualizarEquipamento(int id, String novoNome) {
        sessao.exigirPermissao(Permissao.GERENCIAR_EQUIPAMENTOS);
        Equipamento eq = repo.buscarEquipamentoPorId(id);
        eq.setNome(novoNome);
        repo.salvarTudo();
        return eq;
    }

    public void enviarEquipamentoParaManutencao(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_EQUIPAMENTOS);
        Equipamento eq = repo.buscarEquipamentoPorId(id);
        eq.enviarParaManutencao();
        repo.salvarTudo();
    }

    public void liberarEquipamento(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_EQUIPAMENTOS);
        Equipamento eq = repo.buscarEquipamentoPorId(id);
        eq.liberar();
        repo.salvarTudo();
    }

    public void removerEquipamento(int id) {
        sessao.exigirPermissao(Permissao.GERENCIAR_EQUIPAMENTOS);
        Equipamento eq = repo.buscarEquipamentoPorId(id);
        boolean emFichaAtiva = repo.getFichas().stream()
                .filter(f -> f.isAtiva())
                .flatMap(f -> f.getExercicios().stream())
                .anyMatch(ex -> ex.getEquipamento() == eq);
        if (emFichaAtiva) {
            throw new ValidacaoException("Não é possível remover equipamento usado em ficha de treino ativa.");
        }
        repo.removerEquipamento(eq);
        repo.salvarTudo();
    }
}
