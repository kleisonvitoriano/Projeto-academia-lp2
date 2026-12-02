package academia.service;

import academia.enums.Permissao;
import academia.exception.AvaliacaoVencidaException;
import academia.exception.ValidacaoException;
import academia.model.Aluno;
import academia.model.AvaliacaoFisica;
import academia.model.Equipamento;
import academia.model.Exercicio;
import academia.model.FichaTreino;
import academia.model.Instrutor;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Gerencia avaliações físicas e elaboração de fichas de treino. */
public class TreinoService {
    private final AcademiaRepository repo;
    private final Sessao sessao;

    public TreinoService(AcademiaRepository repo, Sessao sessao) {
        this.repo = repo;
        this.sessao = sessao;
    }

    public AvaliacaoFisica registrarAvaliacaoFisica(int alunoId, int instrutorId, LocalDate data,
                                                    double peso, double altura, double percentualGordura) {
        sessao.exigirPermissao(Permissao.REALIZAR_AVALIACAO_FISICA);
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        Instrutor instrutor = repo.buscarInstrutorPorId(instrutorId);
        AvaliacaoFisica avaliacao = new AvaliacaoFisica(
                repo.proximoIdAvaliacao(), aluno, instrutor, data, peso, altura, percentualGordura);
        repo.adicionarAvaliacao(avaliacao);
        repo.salvarTudo();
        return avaliacao;
    }

    public List<AvaliacaoFisica> listarAvaliacoesDoAluno(int alunoId) {
        sessao.exigirAutenticado();
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        return repo.getAvaliacoes().stream()
                .filter(av -> av.getAluno() == aluno)
                .collect(Collectors.toList());
    }

    /**
     * Elabora nova ficha de treino:
     * - Regra de negócio: aluno precisa ter avaliação física vigente (até 90 dias).
     * - Regra de negócio: ficha precisa conter pelo menos 1 exercício.
     * - Regra de negócio: criar nova ficha desativa automaticamente a ficha ativa anterior do aluno.
     * - Regra de negócio: exercícios não podem usar equipamentos em manutenção.
     */
    public FichaTreino elaborarFichaTreino(int alunoId, int instrutorId, LocalDate dataCriacao,
                                           List<ExercicioDados> itens) {
        sessao.exigirPermissao(Permissao.ELABORAR_FICHA_TREINO);
        if (itens == null || itens.isEmpty()) {
            throw new ValidacaoException("A ficha de treino precisa ter pelo menos um exercício.");
        }
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        Instrutor instrutor = repo.buscarInstrutorPorId(instrutorId);

        boolean temAvaliacaoVigente = repo.getAvaliacoes().stream()
                .anyMatch(av -> av.getAluno() == aluno && av.estaVigente(dataCriacao));
        if (!temAvaliacaoVigente) {
            throw new AvaliacaoVencidaException(
                    "Aluno " + aluno.getNome() + " não possui avaliação física vigente (últimos 90 dias).");
        }

        FichaTreino novaFicha = new FichaTreino(repo.proximoIdFicha(), aluno, instrutor, dataCriacao);
        for (ExercicioDados item : itens) {
            Equipamento eq = item.equipamentoId() == null ? null : repo.buscarEquipamentoPorId(item.equipamentoId());
            novaFicha.adicionarExercicio(new Exercicio(item.nome(), item.series(), item.repeticoes(), eq));
        }

        // Só desativa a anterior após todos os exercícios da nova ficha serem validados
        for (FichaTreino existente : repo.getFichas()) {
            if (existente.getAluno() == aluno && existente.isAtiva()) {
                existente.desativar();
            }
        }

        repo.adicionarFicha(novaFicha);
        repo.salvarTudo();
        return novaFicha;
    }

    public List<FichaTreino> listarFichasDoAluno(int alunoId) {
        sessao.exigirAutenticado();
        Aluno aluno = repo.buscarAlunoPorId(alunoId);
        return repo.getFichas().stream()
                .filter(f -> f.getAluno() == aluno)
                .collect(Collectors.toList());
    }

    public record ExercicioDados(String nome, int series, int repeticoes, Integer equipamentoId) {}
}
