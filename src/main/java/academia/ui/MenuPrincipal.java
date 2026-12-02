package academia.ui;

import academia.enums.Perfil;
import academia.exception.AcademiaException;
import academia.model.Aluno;
import academia.model.Aula;
import academia.model.AulaColetiva;
import academia.model.AulaPersonal;
import academia.model.AvaliacaoFisica;
import academia.model.CheckIn;
import academia.model.Equipamento;
import academia.model.Exercicio;
import academia.model.FichaTreino;
import academia.model.Instrutor;
import academia.model.Matricula;
import academia.model.Modalidade;
import academia.model.Pagamento;
import academia.model.Plano;
import academia.model.PlanoAnual;
import academia.model.PlanoDiario;
import academia.model.PlanoMensal;
import academia.model.Reserva;
import academia.model.Usuario;
import academia.service.AulaService;
import academia.service.AuthService;
import academia.service.CadastroService;
import academia.service.MatriculaService;
import academia.service.RelatorioService;
import academia.service.TreinoService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Interface interativa de terminal para operação do Sistema de Gestão de Academia. */
public class MenuPrincipal {
    private final ConsoleHelper console;
    private final AuthService authService;
    private final CadastroService cadastroService;
    private final MatriculaService matriculaService;
    private final AulaService aulaService;
    private final TreinoService treinoService;
    private final RelatorioService relatorioService;

    public MenuPrincipal(ConsoleHelper console,
                         AuthService authService,
                         CadastroService cadastroService,
                         MatriculaService matriculaService,
                         AulaService aulaService,
                         TreinoService treinoService,
                         RelatorioService relatorioService) {
        this.console = console;
        this.authService = authService;
        this.cadastroService = cadastroService;
        this.matriculaService = matriculaService;
        this.aulaService = aulaService;
        this.treinoService = treinoService;
        this.relatorioService = relatorioService;
    }

    public void iniciar() {
        while (true) {
            if (!authService.getSessao().estaAutenticado()) {
                if (!telaLogin()) {
                    System.out.println("Encerrando o sistema. Até logo!");
                    return;
                }
            }
            if (!exibirMenuPrincipal()) {
                System.out.println("Dados salvos. Encerrando o sistema. Até logo!");
                return;
            }
        }
    }

    private boolean telaLogin() {
        console.titulo("SISTEMA DE GESTÃO DE ACADEMIA - LOGIN");
        System.out.println("  Contas iniciais: admin/admin123 | recepcao/recep123 | instrutor/inst123");
        System.out.println("  (Digite 'sair' no login para encerrar)");
        while (true) {
            String login = console.lerTexto("  Login: ");
            if (login.equalsIgnoreCase("sair")) {
                return false;
            }
            String senha = console.lerTexto("  Senha: ");
            try {
                Usuario u = authService.autenticar(login, senha);
                console.sucesso("Bem-vindo(a), " + u.getLogin() + " [" + u.getPerfil() + "]!");
                return true;
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private boolean exibirMenuPrincipal() {
        Usuario logado = authService.getSessao().getUsuarioLogado();
        console.titulo("MENU PRINCIPAL | Usuário: " + logado.getLogin() + " (" + logado.getPerfil() + ")");
        System.out.println("  1. Alunos (CRUD)");
        System.out.println("  2. Instrutores (CRUD)");
        System.out.println("  3. Planos e Modalidades (CRUD)");
        System.out.println("  4. Matrículas, Pagamentos e Check-in");
        System.out.println("  5. Aulas e Reservas");
        System.out.println("  6. Avaliações Físicas, Fichas de Treino e Equipamentos");
        System.out.println("  7. Relatórios");
        System.out.println("  8. Usuários e Sessão (Trocar Usuário)");
        System.out.println("  0. Sair");

        int op = console.lerInt("  Escolha uma opção: ");
        switch (op) {
            case 1: menuAlunos(); break;
            case 2: menuInstrutores(); break;
            case 3: menuPlanosModalidades(); break;
            case 4: menuMatriculas(); break;
            case 5: menuAulas(); break;
            case 6: menuTreinoEquipamentos(); break;
            case 7: menuRelatorios(); break;
            case 8: menuUsuarios(); break;
            case 0: return false;
            default: console.erro("Opção inválida."); break;
        }
        return true;
    }

    // ---------- 1. ALUNOS ----------

    private void menuAlunos() {
        while (true) {
            console.titulo("GESTÃO DE ALUNOS");
            System.out.println("  1. Cadastrar aluno");
            System.out.println("  2. Listar alunos");
            System.out.println("  3. Buscar aluno por ID");
            System.out.println("  4. Editar aluno");
            System.out.println("  5. Remover aluno");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: cadastrarAluno(); break;
                    case 2: listarAlunos(); break;
                    case 3: buscarAluno(); break;
                    case 4: editarAluno(); break;
                    case 5: removerAluno(); break;
                    case 0: return;
                    default: console.erro("Opção inválida."); break;
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private void cadastrarAluno() {
        String nome = console.lerTexto("  Nome: ");
        String cpf = console.lerTexto("  CPF (11 dígitos): ");
        LocalDate nasc = console.lerData("  Data de nascimento (dd/MM/yyyy): ", null);
        String objetivo = console.lerTextoOpcional("  Objetivo (opcional): ");
        String resp = console.lerTextoOpcional("  Nome do responsável (obrigatório se menor de 18): ");
        Aluno a = cadastroService.cadastrarAluno(nome, cpf, nasc, objetivo, resp);
        console.sucesso("Aluno #" + a.getId() + " (" + a.getNome() + ") cadastrado.");
    }

    private void listarAlunos() {
        List<Aluno> lista = cadastroService.listarAlunos();
        if (lista.isEmpty()) {
            System.out.println("  Nenhum aluno cadastrado.");
            return;
        }
        for (Aluno a : lista) {
            String bloq = a.estaBloqueado() ? " [BLOQUEADO até " + a.getBloqueadoAte().format(ConsoleHelper.FMT_DATA) + "]" : "";
            String resp = a.getNomeResponsavel() != null ? " | Resp: " + a.getNomeResponsavel() : "";
            System.out.printf("  #%d | %s | CPF: %s | Nasc: %s | Obj: %s | Faltas: %d%s%s%n",
                    a.getId(), a.getNome(), a.getCpf(), a.getDataNascimento().format(ConsoleHelper.FMT_DATA),
                    a.getObjetivo() == null ? "-" : a.getObjetivo(), a.getFaltasConsecutivas(), resp, bloq);
        }
    }

    private void buscarAluno() {
        int id = console.lerInt("  ID do aluno: ");
        Aluno a = cadastroService.buscarAluno(id);
        System.out.printf("  Aluno #%d - %s | CPF: %s | Menor de idade: %s | Responsável: %s | Faltas: %d | Bloqueado: %s%n",
                a.getId(), a.getNome(), a.getCpf(), a.ehMenorDeIdade() ? "Sim" : "Não",
                a.getNomeResponsavel() == null ? "-" : a.getNomeResponsavel(),
                a.getFaltasConsecutivas(), a.estaBloqueado() ? "Sim até " + a.getBloqueadoAte() : "Não");
    }

    private void editarAluno() {
        listarAlunos();
        int id = console.lerInt("  ID do aluno a editar: ");
        String nome = console.lerTextoOpcional("  Novo nome (Enter para manter): ");
        String obj = console.lerTextoOpcional("  Novo objetivo (Enter para manter): ");
        String resp = console.lerTextoOpcional("  Novo responsável (Enter para manter): ");
        Aluno a = cadastroService.atualizarAluno(id, nome, obj, resp);
        console.sucesso("Aluno #" + a.getId() + " atualizado.");
    }

    private void removerAluno() {
        listarAlunos();
        int id = console.lerInt("  ID do aluno a remover: ");
        cadastroService.removerAluno(id);
        console.sucesso("Aluno #" + id + " removido.");
    }

    // ---------- 2. INSTRUTORES ----------

    private void menuInstrutores() {
        while (true) {
            console.titulo("GESTÃO DE INSTRUTORES");
            System.out.println("  1. Cadastrar instrutor");
            System.out.println("  2. Listar instrutores");
            System.out.println("  3. Editar instrutor");
            System.out.println("  4. Remover instrutor");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1:
                        String nome = console.lerTexto("  Nome: ");
                        String cpf = console.lerTexto("  CPF (11 dígitos): ");
                        LocalDate nasc = console.lerData("  Data de nascimento (dd/MM/yyyy): ", null);
                        String cref = console.lerTexto("  CREF: ");
                        String esp = console.lerTextoOpcional("  Especialidade: ");
                        Instrutor inst = cadastroService.cadastrarInstrutor(nome, cpf, nasc, cref, esp);
                        console.sucesso("Instrutor #" + inst.getId() + " cadastrado.");
                        break;
                    case 2:
                        listarInstrutores();
                        break;
                    case 3:
                        listarInstrutores();
                        int idEdit = console.lerInt("  ID do instrutor: ");
                        String novoNome = console.lerTextoOpcional("  Novo nome (Enter para manter): ");
                        String novaEsp = console.lerTextoOpcional("  Nova especialidade (Enter para manter): ");
                        cadastroService.atualizarInstrutor(idEdit, novoNome, novaEsp);
                        console.sucesso("Instrutor #" + idEdit + " atualizado.");
                        break;
                    case 4:
                        listarInstrutores();
                        int idRem = console.lerInt("  ID do instrutor a remover: ");
                        cadastroService.removerInstrutor(idRem);
                        console.sucesso("Instrutor #" + idRem + " removido.");
                        break;
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private void listarInstrutores() {
        List<Instrutor> lista = cadastroService.listarInstrutores();
        if (lista.isEmpty()) {
            System.out.println("  Nenhum instrutor cadastrado.");
            return;
        }
        for (Instrutor i : lista) {
            System.out.printf("  #%d | %s | CREF: %s | Esp: %s | Horários ocupados: %d%n",
                    i.getId(), i.getNome(), i.getCref(),
                    i.getEspecialidade() == null ? "-" : i.getEspecialidade(), i.getAgenda().size());
        }
    }

    // ---------- 3. PLANOS E MODALIDADES ----------

    private void menuPlanosModalidades() {
        while (true) {
            console.titulo("PLANOS E MODALIDADES");
            System.out.println("  1. Cadastrar Plano Mensal");
            System.out.println("  2. Cadastrar Plano Anual");
            System.out.println("  3. Cadastrar Plano Diário");
            System.out.println("  4. Listar Planos");
            System.out.println("  5. Remover Plano");
            System.out.println("  6. Cadastrar Modalidade");
            System.out.println("  7. Listar Modalidades");
            System.out.println("  8. Editar Modalidade");
            System.out.println("  9. Remover Modalidade");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: {
                        String nome = console.lerTexto("  Nome do plano: ");
                        double valor = console.lerDouble("  Valor base (R$): ");
                        int dia = console.lerInt("  Dia de vencimento (1 a 28): ");
                        PlanoMensal p = cadastroService.cadastrarPlanoMensal(nome, valor, dia);
                        console.sucesso("Plano Mensal #" + p.getId() + " cadastrado.");
                        break;
                    }
                    case 2: {
                        String nome = console.lerTexto("  Nome do plano: ");
                        double valor = console.lerDouble("  Valor base (R$, desconto de 15% aplicado automaticamente): ");
                        int fid = console.lerInt("  Meses de fidelidade: ");
                        double multa = console.lerDouble("  Percentual de multa sobre meses restantes (%): ");
                        PlanoAnual p = cadastroService.cadastrarPlanoAnual(nome, valor, fid, multa);
                        console.sucesso(String.format("Plano Anual #%d cadastrado (mensalidade c/ desconto: R$ %.2f).",
                                p.getId(), p.calcularMensalidade()));
                        break;
                    }
                    case 3: {
                        String nome = console.lerTexto("  Nome do plano: ");
                        double valor = console.lerDouble("  Valor da diária (R$): ");
                        LocalDate val = console.lerData("  Data de validade (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        PlanoDiario p = cadastroService.cadastrarPlanoDiario(nome, valor, val);
                        console.sucesso("Plano Diário #" + p.getId() + " cadastrado.");
                        break;
                    }
                    case 4:
                        listarPlanos();
                        break;
                    case 5:
                        listarPlanos();
                        cadastroService.removerPlano(console.lerInt("  ID do plano a remover: "));
                        console.sucesso("Plano removido.");
                        break;
                    case 6: {
                        String nome = console.lerTexto("  Nome da modalidade: ");
                        String desc = console.lerTextoOpcional("  Descrição: ");
                        Modalidade m = cadastroService.cadastrarModalidade(nome, desc);
                        console.sucesso("Modalidade #" + m.getId() + " cadastrada.");
                        break;
                    }
                    case 7:
                        listarModalidades();
                        break;
                    case 8: {
                        listarModalidades();
                        int id = console.lerInt("  ID da modalidade: ");
                        String nome = console.lerTextoOpcional("  Novo nome (Enter para manter): ");
                        String desc = console.lerTextoOpcional("  Nova descrição (Enter para manter): ");
                        cadastroService.atualizarModalidade(id, nome, desc);
                        console.sucesso("Modalidade atualizada.");
                        break;
                    }
                    case 9:
                        listarModalidades();
                        cadastroService.removerModalidade(console.lerInt("  ID da modalidade a remover: "));
                        console.sucesso("Modalidade removida.");
                        break;
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private void listarPlanos() {
        List<Plano> lista = cadastroService.listarPlanos();
        if (lista.isEmpty()) {
            System.out.println("  Nenhum plano cadastrado.");
            return;
        }
        for (Plano p : lista) {
            String detalhes;
            if (p instanceof PlanoMensal pm) {
                detalhes = "MENSAL | Venc. dia " + pm.getDiaVencimento();
            } else if (p instanceof PlanoAnual pa) {
                detalhes = String.format("ANUAL | Fidelidade %dm | Multa %.0f%%", pa.getMesesFidelidade(), pa.getPercentualMulta());
            } else if (p instanceof PlanoDiario pd) {
                detalhes = "DIARIO | Válido em " + pd.getDataValidade().format(ConsoleHelper.FMT_DATA);
            } else {
                detalhes = p.getClass().getSimpleName();
            }
            System.out.printf("  #%d | %s | %s | Mensalidade: R$ %.2f | Personal: %s%n",
                    p.getId(), p.getNome(), detalhes, p.calcularMensalidade(),
                    p.permiteAulaPersonal() ? "Sim" : "Não");
        }
    }

    private void listarModalidades() {
        List<Modalidade> lista = cadastroService.listarModalidades();
        if (lista.isEmpty()) {
            System.out.println("  Nenhuma modalidade cadastrada.");
            return;
        }
        for (Modalidade m : lista) {
            System.out.printf("  #%d | %s | %s%n", m.getId(), m.getNome(),
                    m.getDescricao() == null ? "-" : m.getDescricao());
        }
    }

    // ---------- 4. MATRÍCULAS, PAGAMENTOS E CHECK-IN ----------

    private void menuMatriculas() {
        while (true) {
            console.titulo("MATRÍCULAS, PAGAMENTOS E CHECK-IN");
            System.out.println("  1. Criar matrícula");
            System.out.println("  2. Listar matrículas (com pagamentos e check-ins)");
            System.out.println("  3. Trancar matrícula");
            System.out.println("  4. Reativar matrícula");
            System.out.println("  5. Cancelar matrícula (calcula multa pelo plano)");
            System.out.println("  6. Gerar mensalidade do mês");
            System.out.println("  7. Registrar pagamento de mensalidade");
            System.out.println("  8. Registrar check-in na academia");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: {
                        listarAlunos();
                        int alunoId = console.lerInt("  ID do aluno: ");
                        listarPlanos();
                        int planoId = console.lerInt("  ID do plano: ");
                        LocalDate inicio = console.lerData("  Data de início (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        Matricula m = matriculaService.criarMatricula(alunoId, planoId, inicio);
                        console.sucesso("Matrícula #" + m.getId() + " criada com situação " + m.getSituacao() + ".");
                        break;
                    }
                    case 2:
                        listarMatriculasDetalhadas();
                        break;
                    case 3: {
                        listarMatriculasResumidas();
                        int id = console.lerInt("  ID da matrícula para trancar: ");
                        LocalDate hoje = console.lerData("  Data do trancamento (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        matriculaService.trancarMatricula(id, hoje);
                        console.sucesso("Matrícula #" + id + " trancada.");
                        break;
                    }
                    case 4: {
                        listarMatriculasResumidas();
                        int id = console.lerInt("  ID da matrícula para reativar: ");
                        matriculaService.reativarMatricula(id);
                        console.sucesso("Matrícula #" + id + " reativada.");
                        break;
                    }
                    case 5: {
                        listarMatriculasResumidas();
                        int id = console.lerInt("  ID da matrícula para cancelar: ");
                        LocalDate hoje = console.lerData("  Data do cancelamento (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        double multa = matriculaService.cancelarMatricula(id, hoje);
                        console.sucesso(String.format("Matrícula #%d cancelada. Multa aplicada: R$ %.2f.", id, multa));
                        break;
                    }
                    case 6: {
                        listarMatriculasResumidas();
                        int id = console.lerInt("  ID da matrícula: ");
                        YearMonth mes = console.lerMesAno("  Mês de referência (MM/yyyy, Enter=mês atual): ", YearMonth.now());
                        Pagamento p = matriculaService.gerarMensalidade(id, mes);
                        console.sucesso(String.format("Mensalidade #%d gerada: Ref %s | Valor R$ %.2f | Venc: %s.",
                                p.getId(), p.getMesReferencia(), p.getValor(),
                                p.getDataVencimento().format(ConsoleHelper.FMT_DATA)));
                        break;
                    }
                    case 7: {
                        listarMatriculasDetalhadas();
                        int id = console.lerInt("  ID da matrícula: ");
                        YearMonth mes = console.lerMesAno("  Mês de referência (MM/yyyy): ", null);
                        LocalDate dataPag = console.lerData("  Data do pagamento (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        Pagamento p = matriculaService.registrarPagamento(id, mes, dataPag);
                        console.sucesso(String.format("Pagamento confirmado! Base: R$ %.2f | Juros: R$ %.2f | Total: R$ %.2f.",
                                p.getValor(), p.getJurosCobrados(), p.getValor() + p.getJurosCobrados()));
                        break;
                    }
                    case 8: {
                        listarMatriculasResumidas();
                        int id = console.lerInt("  ID da matrícula para check-in: ");
                        LocalDateTime agora = console.lerDataHora("  Data/hora (dd/MM/yyyy HH:mm, Enter=agora): ",
                                LocalDateTime.now().withSecond(0).withNano(0));
                        CheckIn c = matriculaService.registrarCheckIn(id, agora);
                        console.sucesso("Check-in #" + c.getId() + " liberado em " + c.getDataHora().format(ConsoleHelper.FMT_DATA_HORA) + "!");
                        break;
                    }
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private void listarMatriculasResumidas() {
        List<Matricula> lista = matriculaService.listarMatriculas();
        if (lista.isEmpty()) {
            System.out.println("  Nenhuma matrícula cadastrada.");
            return;
        }
        for (Matricula m : lista) {
            System.out.printf("  #%d | Aluno: %s (#%d) | Plano: %s | Início: %s | Situação: %s%n",
                    m.getId(), m.getAluno().getNome(), m.getAluno().getId(),
                    m.getPlano().getNome(), m.getDataInicio().format(ConsoleHelper.FMT_DATA), m.getSituacao());
        }
    }

    private void listarMatriculasDetalhadas() {
        List<Matricula> lista = matriculaService.listarMatriculas();
        if (lista.isEmpty()) {
            System.out.println("  Nenhuma matrícula cadastrada.");
            return;
        }
        for (Matricula m : lista) {
            System.out.printf("  #%d | Aluno: %s | Plano: %s | Início: %s | Situação: %s | Check-ins: %d%n",
                    m.getId(), m.getAluno().getNome(), m.getPlano().getNome(),
                    m.getDataInicio().format(ConsoleHelper.FMT_DATA), m.getSituacao(), m.getCheckIns().size());
            for (Pagamento p : m.getPagamentos()) {
                String statusPag = p.estaPago()
                        ? String.format("PAGO em %s (juros R$ %.2f)", p.getDataPagamento().format(ConsoleHelper.FMT_DATA), p.getJurosCobrados())
                        : String.format("PENDENTE (venc %s)", p.getDataVencimento().format(ConsoleHelper.FMT_DATA));
                System.out.printf("     - Mensalidade #%d | Ref %s | R$ %.2f | %s%n",
                        p.getId(), p.getMesReferencia(), p.getValor(), statusPag);
            }
        }
    }

    // ---------- 5. AULAS E RESERVAS ----------

    private void menuAulas() {
        while (true) {
            console.titulo("AULAS E RESERVAS");
            System.out.println("  1. Criar Aula Coletiva");
            System.out.println("  2. Criar Aula Personal");
            System.out.println("  3. Listar Aulas e Reservas");
            System.out.println("  4. Remover Aula");
            System.out.println("  5. Reservar Aula");
            System.out.println("  6. Cancelar Reserva");
            System.out.println("  7. Reservar Aula Coletiva com Versão (Lock Otimista)");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: {
                        listarModalidades();
                        int modId = console.lerInt("  ID da modalidade: ");
                        listarInstrutores();
                        int instId = console.lerInt("  ID do instrutor: ");
                        LocalDateTime dh = console.lerDataHora("  Data/hora futura (dd/MM/yyyy HH:mm): ", null);
                        int cap = console.lerInt("  Capacidade máxima: ");
                        AulaColetiva ac = aulaService.criarAulaColetiva(modId, instId, dh, cap);
                        console.sucesso("Aula Coletiva #" + ac.getId() + " criada.");
                        break;
                    }
                    case 2: {
                        listarModalidades();
                        int modId = console.lerInt("  ID da modalidade: ");
                        listarInstrutores();
                        int instId = console.lerInt("  ID do instrutor: ");
                        LocalDateTime dh = console.lerDataHora("  Data/hora futura (dd/MM/yyyy HH:mm): ", null);
                        int dur = console.lerInt("  Duração (minutos): ");
                        AulaPersonal ap = aulaService.criarAulaPersonal(modId, instId, dh, dur);
                        console.sucesso("Aula Personal #" + ap.getId() + " criada.");
                        break;
                    }
                    case 3:
                        listarAulasDetalhadas();
                        break;
                    case 4:
                        listarAulasDetalhadas();
                        aulaService.removerAula(console.lerInt("  ID da aula a remover: "));
                        console.sucesso("Aula removida e horário do instrutor liberado.");
                        break;
                    case 5: {
                        listarAulasDetalhadas();
                        int aulaId = console.lerInt("  ID da aula: ");
                        listarMatriculasResumidas();
                        int matId = console.lerInt("  ID da matrícula do aluno: ");
                        Matricula mat = matriculaService.buscarMatricula(matId);
                        Reserva r = aulaService.reservarAula(aulaId, mat.getAluno().getId(), matId);
                        console.sucesso("Reserva #" + r.getId() + " criada com status: " + r.getStatus() + ".");
                        break;
                    }
                    case 6: {
                        listarAulasDetalhadas();
                        int aulaId = console.lerInt("  ID da aula: ");
                        int resId = console.lerInt("  ID da reserva: ");
                        LocalDateTime agora = console.lerDataHora("  Data/hora do cancelamento (dd/MM/yyyy HH:mm, Enter=agora): ",
                                LocalDateTime.now().withSecond(0).withNano(0));
                        aulaService.cancelarReserva(aulaId, resId, agora);
                        console.sucesso("Cancelamento processado (verifique status/lista de espera na listagem).");
                        break;
                    }
                    case 7: {
                        listarAulasDetalhadas();
                        int aulaId = console.lerInt("  ID da aula coletiva: ");
                        int versaoLida = console.lerInt("  Versão lida pelo atendente: ");
                        listarMatriculasResumidas();
                        int matId = console.lerInt("  ID da matrícula do aluno: ");
                        Matricula mat = matriculaService.buscarMatricula(matId);
                        Reserva r = aulaService.reservarAulaColetivaComVersao(aulaId, mat.getAluno().getId(), matId, versaoLida);
                        console.sucesso("Reserva #" + r.getId() + " confirmada com lock otimista! Status: " + r.getStatus());
                        break;
                    }
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private void listarAulasDetalhadas() {
        List<Aula> lista = aulaService.listarAulas();
        if (lista.isEmpty()) {
            System.out.println("  Nenhuma aula cadastrada.");
            return;
        }
        for (Aula a : lista) {
            if (a instanceof AulaColetiva ac) {
                System.out.printf("  #%d [COLETIVA] %s | Instr: %s | %s | Vagas livres: %d/%d | Fila: %d | Versão: %d%n",
                        ac.getId(), ac.getModalidade().getNome(), ac.getInstrutor().getNome(),
                        ac.getDataHora().format(ConsoleHelper.FMT_DATA_HORA),
                        ac.vagasDisponiveis(), ac.getCapacidadeMaxima(), ac.tamanhoListaEspera(), ac.getVersao());
            } else if (a instanceof AulaPersonal ap) {
                System.out.printf("  #%d [PERSONAL] %s | Instr: %s | %s | %d min | %s%n",
                        ap.getId(), ap.getModalidade().getNome(), ap.getInstrutor().getNome(),
                        ap.getDataHora().format(ConsoleHelper.FMT_DATA_HORA), ap.getDuracaoMinutos(),
                        ap.estaDisponivel() ? "DISPONÍVEL" : "RESERVADA");
            }
            for (Reserva r : a.getReservas()) {
                System.out.printf("     - Reserva #%d | Aluno: %s | Status: %s%n",
                        r.getId(), r.getAluno().getNome(), r.getStatus());
            }
        }
    }

    // ---------- 6. AVALIAÇÃO FÍSICA, FICHAS E EQUIPAMENTOS ----------

    private void menuTreinoEquipamentos() {
        while (true) {
            console.titulo("AVALIAÇÃO FÍSICA, FICHAS DE TREINO E EQUIPAMENTOS");
            System.out.println("  1. Registrar Avaliação Física");
            System.out.println("  2. Listar Avaliações Físicas de um Aluno");
            System.out.println("  3. Elaborar Ficha de Treino");
            System.out.println("  4. Listar Fichas de Treino de um Aluno");
            System.out.println("  5. Cadastrar Equipamento");
            System.out.println("  6. Listar Equipamentos");
            System.out.println("  7. Editar Equipamento");
            System.out.println("  8. Enviar Equipamento para Manutenção");
            System.out.println("  9. Liberar Equipamento da Manutenção");
            System.out.println("  10. Remover Equipamento");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: {
                        listarAlunos();
                        int alunoId = console.lerInt("  ID do aluno: ");
                        listarInstrutores();
                        int instId = console.lerInt("  ID do instrutor: ");
                        LocalDate data = console.lerData("  Data (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        double peso = console.lerDouble("  Peso (kg): ");
                        double altura = console.lerDouble("  Altura (m, ex: 1.75): ");
                        double gordura = console.lerDouble("  Percentual de gordura (%): ");
                        AvaliacaoFisica av = treinoService.registrarAvaliacaoFisica(alunoId, instId, data, peso, altura, gordura);
                        console.sucesso(String.format("Avaliação #%d registrada! IMC: %.2f | Vigente: %s.",
                                av.getId(), av.calcularIMC(), av.estaVigente() ? "Sim" : "Não"));
                        break;
                    }
                    case 2: {
                        listarAlunos();
                        int alunoId = console.lerInt("  ID do aluno: ");
                        List<AvaliacaoFisica> avs = treinoService.listarAvaliacoesDoAluno(alunoId);
                        if (avs.isEmpty()) {
                            System.out.println("  Nenhuma avaliação encontrada para este aluno.");
                        }
                        for (AvaliacaoFisica av : avs) {
                            System.out.printf("  #%d | Data: %s | Instrutor: %s | Peso: %.1fkg | Alt: %.2fm | Gordura: %.1f%% | IMC: %.2f | %s%n",
                                    av.getId(), av.getData().format(ConsoleHelper.FMT_DATA), av.getInstrutor().getNome(),
                                    av.getPeso(), av.getAltura(), av.getPercentualGordura(), av.calcularIMC(),
                                    av.estaVigente() ? "VIGENTE" : "VENCIDA");
                        }
                        break;
                    }
                    case 3:
                        elaborarFicha();
                        break;
                    case 4: {
                        listarAlunos();
                        int alunoId = console.lerInt("  ID do aluno: ");
                        List<FichaTreino> fichas = treinoService.listarFichasDoAluno(alunoId);
                        if (fichas.isEmpty()) {
                            System.out.println("  Nenhuma ficha de treino encontrada.");
                        }
                        for (FichaTreino f : fichas) {
                            String alerta = f.possuiEquipamentoEmManutencao() ? " [ATENÇÃO: equipamento em manutenção]" : "";
                            System.out.printf("  Ficha #%d | Criada em: %s | Instr: %s | %s%s%n",
                                    f.getId(), f.getDataCriacao().format(ConsoleHelper.FMT_DATA),
                                    f.getInstrutor().getNome(), f.isAtiva() ? "ATIVA" : "INATIVA", alerta);
                            for (Exercicio ex : f.getExercicios()) {
                                String eq = ex.getEquipamento() == null ? "Livre"
                                        : ex.getEquipamento().getNome() + (ex.getEquipamento().isEmManutencao() ? " (EM MANUTENÇÃO)" : "");
                                System.out.printf("     - %s: %dx%d | Equipamento: %s%n",
                                        ex.getNome(), ex.getSeries(), ex.getRepeticoes(), eq);
                            }
                        }
                        break;
                    }
                    case 5: {
                        String nome = console.lerTexto("  Nome do equipamento: ");
                        Equipamento eq = cadastroService.cadastrarEquipamento(nome);
                        console.sucesso("Equipamento #" + eq.getId() + " cadastrado.");
                        break;
                    }
                    case 6:
                        listarEquipamentos();
                        break;
                    case 7: {
                        listarEquipamentos();
                        int id = console.lerInt("  ID do equipamento: ");
                        String nome = console.lerTexto("  Novo nome: ");
                        cadastroService.atualizarEquipamento(id, nome);
                        console.sucesso("Equipamento atualizado.");
                        break;
                    }
                    case 8:
                        listarEquipamentos();
                        cadastroService.enviarEquipamentoParaManutencao(console.lerInt("  ID do equipamento: "));
                        console.sucesso("Equipamento enviado para manutenção.");
                        break;
                    case 9:
                        listarEquipamentos();
                        cadastroService.liberarEquipamento(console.lerInt("  ID do equipamento: "));
                        console.sucesso("Equipamento liberado para uso.");
                        break;
                    case 10:
                        listarEquipamentos();
                        cadastroService.removerEquipamento(console.lerInt("  ID do equipamento a remover: "));
                        console.sucesso("Equipamento removido.");
                        break;
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    private void elaborarFicha() {
        listarAlunos();
        int alunoId = console.lerInt("  ID do aluno: ");
        listarInstrutores();
        int instId = console.lerInt("  ID do instrutor: ");
        LocalDate data = console.lerData("  Data de criação (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
        int qtd = console.lerInt("  Quantos exercícios deseja adicionar? ");
        listarEquipamentos();
        List<TreinoService.ExercicioDados> itens = new ArrayList<>();
        for (int i = 1; i <= qtd; i++) {
            System.out.println("  -- Exercício " + i + " --");
            String nome = console.lerTexto("  Nome do exercício: ");
            int series = console.lerInt("  Séries: ");
            int reps = console.lerInt("  Repetições: ");
            Integer eqId = console.lerIntOpcional("  ID do equipamento (Enter para exercício livre): ");
            itens.add(new TreinoService.ExercicioDados(nome, series, reps, eqId));
        }
        FichaTreino f = treinoService.elaborarFichaTreino(alunoId, instId, data, itens);
        console.sucesso("Ficha de treino #" + f.getId() + " criada com " + f.getExercicios().size() + " exercício(s)!");
    }

    private void listarEquipamentos() {
        List<Equipamento> lista = cadastroService.listarEquipamentos();
        if (lista.isEmpty()) {
            System.out.println("  Nenhum equipamento cadastrado.");
            return;
        }
        for (Equipamento e : lista) {
            System.out.printf("  #%d | %s | Status: %s%n",
                    e.getId(), e.getNome(), e.isEmManutencao() ? "EM MANUTENÇÃO" : "DISPONÍVEL");
        }
    }

    // ---------- 7. RELATÓRIOS ----------

    private void menuRelatorios() {
        while (true) {
            console.titulo("RELATÓRIOS");
            System.out.println("  1. Relatório de Inadimplentes e Mensalidades em Atraso");
            System.out.println("  2. Relatório de Frequência (Check-ins por período)");
            System.out.println("  3. Relatório de Ocupação das Aulas e Lista de Espera");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: {
                        LocalDate ref = console.lerData("  Data de referência (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        List<String> linhas = relatorioService.gerarRelatorioInadimplentes(ref);
                        if (linhas.isEmpty()) {
                            System.out.println("  Nenhuma mensalidade em atraso.");
                        } else {
                            linhas.forEach(l -> System.out.println("  " + l));
                        }
                        break;
                    }
                    case 2: {
                        LocalDate ini = console.lerData("  Data inicial (dd/MM/yyyy, Enter=30 dias atrás): ", LocalDate.now().minusDays(30));
                        LocalDate fim = console.lerData("  Data final (dd/MM/yyyy, Enter=hoje): ", LocalDate.now());
                        Map<String, Long> freq = relatorioService.gerarRelatorioFrequencia(ini, fim);
                        if (freq.isEmpty()) {
                            System.out.println("  Nenhum check-in registrado no período.");
                        } else {
                            freq.forEach((aluno, qtd) -> System.out.printf("  %s: %d check-in(s)%n", aluno, qtd));
                        }
                        break;
                    }
                    case 3: {
                        List<String> linhas = relatorioService.gerarRelatorioOcupacaoAulas();
                        if (linhas.isEmpty()) {
                            System.out.println("  Nenhuma aula cadastrada.");
                        } else {
                            linhas.forEach(l -> System.out.println("  " + l));
                        }
                        break;
                    }
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }

    // ---------- 8. USUÁRIOS E SESSÃO ----------

    private void menuUsuarios() {
        while (true) {
            console.titulo("USUÁRIOS E SESSÃO");
            System.out.println("  1. Cadastrar novo usuário (ADMIN)");
            System.out.println("  2. Listar usuários (ADMIN)");
            System.out.println("  3. Trocar de usuário (Logout)");
            System.out.println("  0. Voltar");
            int op = console.lerInt("  Opção: ");
            try {
                switch (op) {
                    case 1: {
                        String login = console.lerTexto("  Login: ");
                        String senha = console.lerTexto("  Senha (mínimo 4 caracteres): ");
                        System.out.println("  Perfis: 1=ADMIN | 2=RECEPCIONISTA | 3=INSTRUTOR");
                        int p = console.lerInt("  Perfil: ");
                        Perfil perfil = (p == 1) ? Perfil.ADMIN : (p == 2) ? Perfil.RECEPCIONISTA : Perfil.INSTRUTOR;
                        Integer instId = null;
                        if (perfil == Perfil.INSTRUTOR) {
                            listarInstrutores();
                            instId = console.lerIntOpcional("  ID do instrutor vinculado (opcional): ");
                        }
                        Usuario u = authService.cadastrarUsuario(login, senha, perfil, instId);
                        console.sucesso("Usuário '" + u.getLogin() + "' [" + u.getPerfil() + "] criado.");
                        break;
                    }
                    case 2: {
                        for (Usuario u : authService.listarUsuarios()) {
                            String inst = u.getInstrutor() == null ? "-" : u.getInstrutor().getNome();
                            System.out.printf("  #%d | Login: %s | Perfil: %s | Instrutor: %s%n",
                                    u.getId(), u.getLogin(), u.getPerfil(), inst);
                        }
                        break;
                    }
                    case 3:
                        authService.logout();
                        console.sucesso("Sessão encerrada.");
                        return;
                    case 0:
                        return;
                    default:
                        console.erro("Opção inválida.");
                }
            } catch (AcademiaException e) {
                console.erro(e.getMessage());
            }
        }
    }
}
