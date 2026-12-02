package academia;

import academia.enums.Perfil;
import academia.enums.SituacaoMatricula;
import academia.enums.StatusReserva;
import academia.exception.AcessoNegadoException;
import academia.exception.AlunoBloqueadoException;
import academia.exception.AutenticacaoException;
import academia.exception.AvaliacaoVencidaException;
import academia.exception.ConflitoHorarioException;
import academia.exception.EquipamentoIndisponivelException;
import academia.exception.PagamentoDuplicadoException;
import academia.exception.PermissaoNegadaException;
import academia.exception.PlanoNaoPermiteAulaPersonalException;
import academia.exception.ReservaInvalidaException;
import academia.exception.ResponsavelObrigatorioException;
import academia.exception.TrancamentoNaoPermitidoException;
import academia.exception.TransicaoEstadoInvalidaException;
import academia.exception.VagaIndisponivelException;
import academia.model.Aluno;
import academia.model.AulaColetiva;
import academia.model.AulaPersonal;
import academia.model.AvaliacaoFisica;
import academia.model.Equipamento;
import academia.model.FichaTreino;
import academia.model.Instrutor;
import academia.model.Matricula;
import academia.model.Modalidade;
import academia.model.Pagamento;
import academia.model.PlanoAnual;
import academia.model.PlanoDiario;
import academia.model.PlanoMensal;
import academia.model.Reserva;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;
import academia.service.AulaService;
import academia.service.AuthService;
import academia.service.CadastroService;
import academia.service.MatriculaService;
import academia.service.RelatorioService;
import academia.service.TreinoService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Bateria de testes automatizados validando regras de negócio, perfis, polimorfismo e persistência. */
public class SistemaAcademiaTest {
    private static int testesPassados = 0;

    public static void main(String[] args) throws IOException {
        Path tempDir = Files.createTempDirectory("academia-test-");
        try {
            executarTodos(tempDir);
            System.out.println("====================================================");
            System.out.println("TODOS OS " + testesPassados + " TESTES PASSARAM COM SUCESSO!");
            System.out.println("====================================================");
        } finally {
            limparDiretorio(tempDir);
        }
    }

    private static void executarTodos(Path dir) {
        AcademiaRepository repo = new AcademiaRepository(dir);
        repo.inicializarDadosPadraoSeVazio();
        Sessao sessao = new Sessao();

        AuthService auth = new AuthService(repo, sessao);
        CadastroService cadastro = new CadastroService(repo, sessao);
        MatriculaService matriculaSrv = new MatriculaService(repo, sessao);
        AulaService aulaSrv = new AulaService(repo, sessao);
        TreinoService treinoSrv = new TreinoService(repo, sessao);
        RelatorioService relatorioSrv = new RelatorioService(repo, sessao);

        // 1. Autenticação e Autorização
        esperarExcecao(AutenticacaoException.class, () -> auth.autenticar("admin", "errada"), "Login com senha inválida");
        auth.autenticar("recepcao", "recep123");
        esperarExcecao(PermissaoNegadaException.class, () -> auth.listarUsuarios(), "Recepcionista não lista usuários");
        esperarExcecao(PermissaoNegadaException.class,
                () -> cadastro.cadastrarPlanoMensal("VIP", 200, 5), "Recepcionista não cria planos");
        esperarExcecao(PermissaoNegadaException.class,
                () -> treinoSrv.registrarAvaliacaoFisica(1, 1, LocalDate.now(), 70, 1.75, 18),
                "Recepcionista não faz avaliação física");

        auth.autenticar("instrutor", "inst123");
        esperarExcecao(PermissaoNegadaException.class,
                () -> cadastro.cadastrarAluno("Teste", "99988877766", LocalDate.of(2000, 1, 1), "Força", null),
                "Instrutor não cadastra aluno");

        auth.autenticar("admin", "admin123");
        verificar(auth.listarUsuarios().size() == 3, "Admin lista 3 usuários iniciais");

        // 2. Aluno menor de idade exige responsável (construtor e setters)
        esperarExcecao(ResponsavelObrigatorioException.class,
                () -> cadastro.cadastrarAluno("Menor Sem Resp", "66677788899", LocalDate.now().minusYears(15), " Saúde", null),
                "Menor de idade sem responsável bloqueado");

        Aluno alunoMaior = cadastro.cadastrarAluno("Maria Clara", "77788899900", LocalDate.of(1998, 4, 15), "Força", null);
        esperarExcecao(ResponsavelObrigatorioException.class,
                () -> alunoMaior.setDataNascimento(LocalDate.now().minusYears(16)),
                "Alterar data para menor sem responsável bloqueado");

        // 3. Polimorfismo de Planos + vencimento do PlanoMensal + multa do PlanoAnual
        PlanoMensal pm = cadastro.cadastrarPlanoMensal("Mensal Dia 15", 100.0, 15);
        PlanoAnual pa = cadastro.cadastrarPlanoAnual("Anual Teste", 100.0, 12, 20.0);
        PlanoDiario pd = cadastro.cadastrarPlanoDiario("Diária Teste", 30.0, LocalDate.now());

        verificar(Math.abs(pm.calcularMensalidade() - 100.0) < 0.01, "PlanoMensal mensalidade = base");
        verificar(Math.abs(pa.calcularMensalidade() - 85.0) < 0.01, "PlanoAnual mensalidade = 15% desconto");
        verificar(!pd.permiteAulaPersonal() && pm.permiteAulaPersonal() && pa.permiteAulaPersonal(),
                "Permissão de personal polimórfica");

        // Matrícula com PlanoMensal usa diaVencimento (15)
        Matricula matMensal = matriculaSrv.criarMatricula(alunoMaior.getId(), pm.getId(), LocalDate.now().minusMonths(2));
        YearMonth mesPassado = YearMonth.now().minusMonths(2);
        Pagamento pagMensal = matriculaSrv.gerarMensalidade(matMensal.getId(), mesPassado);
        verificar(pagMensal.getDataVencimento().getDayOfMonth() == 15, "PlanoMensal respeita diaVencimento");

        // Pagamento duplicado bloqueado
        esperarExcecao(PagamentoDuplicadoException.class,
                () -> matriculaSrv.gerarMensalidade(matMensal.getId(), mesPassado),
                "Não gera duas mensalidades no mesmo mês");

        // Check-in com atraso > 30 dias vence a matrícula automaticamente e nega acesso
        esperarExcecao(AcessoNegadoException.class,
                () -> matriculaSrv.registrarCheckIn(matMensal.getId(), LocalDateTime.now()),
                "Inadimplência > 30 dias vence matrícula no check-in");
        verificar(matMensal.getSituacao() == SituacaoMatricula.VENCIDA, "Matrícula passou para VENCIDA");

        // Pagar mensalidade atrasada cobra juros e reativa matrícula
        Pagamento pago = matriculaSrv.registrarPagamento(matMensal.getId(), mesPassado, LocalDate.now());
        verificar(pago.getJurosCobrados() > 0, "Juros cobrados por atraso");
        verificar(matMensal.getSituacao() == SituacaoMatricula.ATIVA, "Matrícula VENCIDA reativada após quitação");
        esperarExcecao(PagamentoDuplicadoException.class,
                () -> matriculaSrv.registrarPagamento(matMensal.getId(), mesPassado, LocalDate.now()),
                "Impede pagar duas vezes a mesma mensalidade");

        // Check-in ok e 2º check-in no mesmo dia bloqueado
        matriculaSrv.registrarCheckIn(matMensal.getId(), LocalDateTime.now());
        esperarExcecao(AcessoNegadoException.class,
                () -> matriculaSrv.registrarCheckIn(matMensal.getId(), LocalDateTime.now()),
                "Bloqueia 2 check-ins no mesmo dia");

        // Trancamento e regra de 1 trancamento a cada 12 meses + cancelamento final
        matriculaSrv.trancarMatricula(matMensal.getId(), LocalDate.now());
        verificar(matMensal.getSituacao() == SituacaoMatricula.TRANCADA, "Matrícula trancada");
        matriculaSrv.reativarMatricula(matMensal.getId());
        esperarExcecao(TrancamentoNaoPermitidoException.class,
                () -> matriculaSrv.trancarMatricula(matMensal.getId(), LocalDate.now().plusMonths(3)),
                "Bloqueia 2º trancamento em menos de 12 meses");

        double multaMensal = matriculaSrv.cancelarMatricula(matMensal.getId(), LocalDate.now());
        verificar(multaMensal == 0.0, "PlanoMensal cancela sem multa");
        esperarExcecao(TransicaoEstadoInvalidaException.class,
                () -> matriculaSrv.reativarMatricula(matMensal.getId()),
                "Matrícula CANCELADA não reativa");

        // Cancelamento de PlanoAnual cobra multa proporcional
        Matricula matAnual = matriculaSrv.criarMatricula(alunoMaior.getId(), pa.getId(), LocalDate.now().minusMonths(2));
        double multaAnual = matriculaSrv.cancelarMatricula(matAnual.getId(), LocalDate.now());
        verificar(multaAnual > 0.0, "PlanoAnual cobra multa ao cancelar antes da fidelidade");

        // 4. Polimorfismo de Aulas, Lista de Espera, Cancelamento < 2h, Bloqueio 3 faltas e Lock Otimista
        Matricula matAtivaMaria = matriculaSrv.criarMatricula(alunoMaior.getId(), pm.getId(), LocalDate.now());
        Instrutor inst = cadastro.listarInstrutores().get(0);
        Modalidade mod = cadastro.listarModalidades().get(0);
        LocalDateTime horarioAula = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);

        AulaColetiva coletiva = aulaSrv.criarAulaColetiva(mod.getId(), inst.getId(), horarioAula, 1);
        esperarExcecao(ConflitoHorarioException.class,
                () -> aulaSrv.criarAulaPersonal(mod.getId(), inst.getId(), horarioAula, 60),
                "Instrutor não pode ter duas aulas no mesmo horário");

        Aluno ana = repo.buscarAlunoPorId(1);
        Matricula matAna = repo.buscarMatriculaPorId(1);

        int versaoAntes = coletiva.getVersao();
        Reserva r1 = aulaSrv.reservarAulaColetivaComVersao(coletiva.getId(), ana.getId(), matAna.getId(), versaoAntes);
        verificar(r1.getStatus() == StatusReserva.CONFIRMADA, "1ª reserva confirmada com lock otimista");

        // Versão antiga falha com lock otimista
        esperarExcecao(VagaIndisponivelException.class,
                () -> aulaSrv.reservarAulaColetivaComVersao(coletiva.getId(), alunoMaior.getId(), matAtivaMaria.getId(), versaoAntes),
                "Lock otimista rejeita versão desatualizada");

        // Reserva duplicada bloqueada
        esperarExcecao(ReservaInvalidaException.class,
                () -> aulaSrv.reservarAula(coletiva.getId(), ana.getId(), matAna.getId()),
                "Aluno não reserva mesma aula duas vezes");

        // 2º aluno entra na lista de espera
        Reserva r2 = aulaSrv.reservarAula(coletiva.getId(), alunoMaior.getId(), matAtivaMaria.getId());
        verificar(r2.getStatus() == StatusReserva.LISTA_ESPERA, "Aula lotada manda para lista de espera");

        // 1º cancela com > 2h -> 2º promovido automaticamente
        aulaSrv.cancelarReserva(coletiva.getId(), r1.getId(), horarioAula.minusHours(5));
        verificar(r1.getStatus() == StatusReserva.CANCELADA, "Cancelamento antecipado sem falta");
        verificar(r2.getStatus() == StatusReserva.CONFIRMADA, "Lista de espera promovida automaticamente");

        // Cancelar com menos de 2h vira FALTA
        aulaSrv.cancelarReserva(coletiva.getId(), r2.getId(), horarioAula.minusMinutes(30));
        verificar(r2.getStatus() == StatusReserva.FALTA, "Cancelamento com < 2h vira falta");
        verificar(alunoMaior.getFaltasConsecutivas() == 1, "Falta contabilizada no aluno");

        // 3 faltas bloqueiam reservas por 7 dias
        alunoMaior.registrarFalta();
        alunoMaior.registrarFalta();
        verificar(alunoMaior.estaBloqueado(), "3 faltas consecutivas bloqueiam aluno por 7 dias");
        esperarExcecao(AlunoBloqueadoException.class,
                () -> aulaSrv.reservarAula(coletiva.getId(), alunoMaior.getId(), matAtivaMaria.getId()),
                "Aluno bloqueado não consegue reservar aula");

        // Aula Personal rejeita Plano Diário
        AulaPersonal personal = aulaSrv.criarAulaPersonal(mod.getId(), inst.getId(), horarioAula.plusHours(2), 60);
        Aluno pedroDiario = repo.buscarAlunoPorId(3);
        Matricula matDiario = repo.buscarMatriculaPorId(3);
        esperarExcecao(PlanoNaoPermiteAulaPersonalException.class,
                () -> aulaSrv.reservarAula(personal.getId(), pedroDiario.getId(), matDiario.getId()),
                "Plano diário não permite aula personal");

        // Plano Diário bloqueia check-in fora da data de validade
        esperarExcecao(AcessoNegadoException.class,
                () -> matriculaSrv.registrarCheckIn(matDiario.getId(), LocalDateTime.now().plusDays(1)),
                "Plano diário só dá acesso na data de validade");

        // 5. Avaliação Física, Equipamento em Manutenção e Ficha de Treino
        esperarExcecao(AvaliacaoVencidaException.class,
                () -> treinoSrv.elaborarFichaTreino(alunoMaior.getId(), inst.getId(), LocalDate.now(),
                        List.of(new TreinoService.ExercicioDados("Agachamento", 4, 10, null))),
                "Ficha de treino exige avaliação física vigente");

        AvaliacaoFisica avMaria = treinoSrv.registrarAvaliacaoFisica(
                alunoMaior.getId(), inst.getId(), LocalDate.now(), 60.0, 1.65, 21.5);
        verificar(avMaria.estaVigente(), "Avaliação física recém-criada está vigente");

        Equipamento eqManut = cadastro.cadastrarEquipamento("Cadeira Extensora");
        cadastro.enviarEquipamentoParaManutencao(eqManut.getId());
        esperarExcecao(EquipamentoIndisponivelException.class,
                () -> treinoSrv.elaborarFichaTreino(alunoMaior.getId(), inst.getId(), LocalDate.now(),
                        List.of(new TreinoService.ExercicioDados("Extensão", 3, 12, eqManut.getId()))),
                "Equipamento em manutenção não pode ser prescrito");

        cadastro.liberarEquipamento(eqManut.getId());
        FichaTreino f1 = treinoSrv.elaborarFichaTreino(alunoMaior.getId(), inst.getId(), LocalDate.now(),
                List.of(new TreinoService.ExercicioDados("Extensão", 3, 12, eqManut.getId())));
        FichaTreino f2 = treinoSrv.elaborarFichaTreino(alunoMaior.getId(), inst.getId(), LocalDate.now(),
                List.of(new TreinoService.ExercicioDados("Agachamento Livre", 4, 10, null)));
        verificar(!f1.isAtiva() && f2.isAtiva(), "Nova ficha desativa ficha anterior automaticamente");

        // 6. Relatórios e CRUD de edição/remoção
        List<String> inadimplentes = relatorioSrv.gerarRelatorioInadimplentes(LocalDate.now());
        verificar(!inadimplentes.isEmpty(), "Relatório de inadimplentes retorna mensalidades atrasadas");
        Map<String, Long> freq = relatorioSrv.gerarRelatorioFrequencia(LocalDate.now().minusDays(7), LocalDate.now());
        verificar(!freq.isEmpty(), "Relatório de frequência contabiliza check-ins");
        List<String> ocupacao = relatorioSrv.gerarRelatorioOcupacaoAulas();
        verificar(ocupacao.size() >= 3, "Relatório de ocupação lista aulas");

        // Remoção de entidade sem vínculos ativos
        Aluno tempAluno = cadastro.cadastrarAluno("Temporário", "12312312312", LocalDate.of(1995, 1, 1), "Teste", null);
        cadastro.atualizarAluno(tempAluno.getId(), "Temporário Editado", "Resistência", null);
        verificar(cadastro.buscarAluno(tempAluno.getId()).getNome().equals("Temporário Editado"), "Edição de aluno funciona");
        cadastro.removerAluno(tempAluno.getId());

        // 7. Persistência em arquivo (round-trip completo)
        int qtdAlunos = repo.getAlunos().size();
        int qtdMatriculas = repo.getMatriculas().size();
        int qtdAulas = repo.getAulas().size();
        int qtdFichas = repo.getFichas().size();
        int versaoColetiva = coletiva.getVersao();

        AcademiaRepository repoRecarregado = new AcademiaRepository(dir);
        repoRecarregado.carregarTudo();

        verificar(repoRecarregado.getAlunos().size() == qtdAlunos, "Persistência preserva alunos");
        verificar(repoRecarregado.getMatriculas().size() == qtdMatriculas, "Persistência preserva matrículas");
        verificar(repoRecarregado.getAulas().size() == qtdAulas, "Persistência preserva aulas");
        verificar(repoRecarregado.getFichas().size() == qtdFichas, "Persistência preserva fichas de treino");

        AulaColetiva coletivaRecarregada = (AulaColetiva) repoRecarregado.buscarAulaPorId(coletiva.getId());
        verificar(coletivaRecarregada.getVersao() == versaoColetiva, "Persistência preserva versão (lock otimista)");
        verificar(repoRecarregado.buscarAlunoPorId(alunoMaior.getId()).estaBloqueado(),
                "Persistência preserva bloqueio por faltas");
        verificar(repoRecarregado.buscarUsuarioPorLogin("admin").autenticar("admin123"),
                "Persistência preserva hash de senha e autenticação");
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
        testesPassados++;
        System.out.println("  [PASS] " + descricao);
    }

    private static void esperarExcecao(Class<? extends Throwable> tipo, Runnable acao, String descricao) {
        try {
            acao.run();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                testesPassados++;
                System.out.println("  [PASS] " + descricao + " (" + tipo.getSimpleName() + ")");
                return;
            }
            throw new AssertionError("FALHOU (" + descricao + "): esperado " + tipo.getSimpleName()
                    + ", obtido " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
        }
        throw new AssertionError("FALHOU (" + descricao + "): nenhuma exceção lançada, esperado " + tipo.getSimpleName());
    }

    private static void limparDiretorio(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return;
        }
        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) {}
            });
        }
    }
}
