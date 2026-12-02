package academia.repository;

import academia.enums.Perfil;
import academia.enums.SituacaoMatricula;
import academia.enums.StatusReserva;
import academia.exception.EntidadeNaoEncontradaException;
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

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório central do sistema. Mantém todas as coleções em memória e
 * realiza a persistência em arquivos texto estruturados na pasta configurada.
 */
public class AcademiaRepository {
    private final Path diretorio;

    private final List<Aluno> alunos = new ArrayList<>();
    private final List<Instrutor> instrutores = new ArrayList<>();
    private final List<Plano> planos = new ArrayList<>();
    private final List<Modalidade> modalidades = new ArrayList<>();
    private final List<Equipamento> equipamentos = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Matricula> matriculas = new ArrayList<>();
    private final List<Aula> aulas = new ArrayList<>();
    private final List<AvaliacaoFisica> avaliacoes = new ArrayList<>();
    private final List<FichaTreino> fichas = new ArrayList<>();

    private int proxIdAluno = 1;
    private int proxIdInstrutor = 1;
    private int proxIdPlano = 1;
    private int proxIdModalidade = 1;
    private int proxIdEquipamento = 1;
    private int proxIdUsuario = 1;
    private int proxIdMatricula = 1;
    private int proxIdAula = 1;
    private int proxIdAvaliacao = 1;
    private int proxIdFicha = 1;

    public AcademiaRepository(Path diretorio) {
        this.diretorio = diretorio;
    }

    public boolean existeBaseSalva() {
        return Files.exists(diretorio.resolve("usuarios.txt"));
    }

    // ---------- geradores de ID ----------

    public int proximoIdAluno() { return proxIdAluno++; }
    public int proximoIdInstrutor() { return proxIdInstrutor++; }
    public int proximoIdPlano() { return proxIdPlano++; }
    public int proximoIdModalidade() { return proxIdModalidade++; }
    public int proximoIdEquipamento() { return proxIdEquipamento++; }
    public int proximoIdUsuario() { return proxIdUsuario++; }
    public int proximoIdMatricula() { return proxIdMatricula++; }
    public int proximoIdAula() { return proxIdAula++; }
    public int proximoIdAvaliacao() { return proxIdAvaliacao++; }
    public int proximoIdFicha() { return proxIdFicha++; }

    // ---------- coleções e buscas ----------

    public void adicionarAluno(Aluno a) { alunos.add(a); }
    public boolean removerAluno(Aluno a) { return alunos.remove(a); }
    public List<Aluno> getAlunos() { return Collections.unmodifiableList(alunos); }
    public Aluno buscarAlunoPorId(int id) {
        return alunos.stream().filter(a -> a.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Aluno #" + id + " não encontrado."));
    }

    public void adicionarInstrutor(Instrutor i) { instrutores.add(i); }
    public boolean removerInstrutor(Instrutor i) { return instrutores.remove(i); }
    public List<Instrutor> getInstrutores() { return Collections.unmodifiableList(instrutores); }
    public Instrutor buscarInstrutorPorId(int id) {
        return instrutores.stream().filter(i -> i.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Instrutor #" + id + " não encontrado."));
    }

    public void adicionarPlano(Plano p) { planos.add(p); }
    public boolean removerPlano(Plano p) { return planos.remove(p); }
    public List<Plano> getPlanos() { return Collections.unmodifiableList(planos); }
    public Plano buscarPlanoPorId(int id) {
        return planos.stream().filter(p -> p.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Plano #" + id + " não encontrado."));
    }

    public void adicionarModalidade(Modalidade m) { modalidades.add(m); }
    public boolean removerModalidade(Modalidade m) { return modalidades.remove(m); }
    public List<Modalidade> getModalidades() { return Collections.unmodifiableList(modalidades); }
    public Modalidade buscarModalidadePorId(int id) {
        return modalidades.stream().filter(m -> m.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Modalidade #" + id + " não encontrada."));
    }

    public void adicionarEquipamento(Equipamento e) { equipamentos.add(e); }
    public boolean removerEquipamento(Equipamento e) { return equipamentos.remove(e); }
    public List<Equipamento> getEquipamentos() { return Collections.unmodifiableList(equipamentos); }
    public Equipamento buscarEquipamentoPorId(int id) {
        return equipamentos.stream().filter(e -> e.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Equipamento #" + id + " não encontrado."));
    }

    public void adicionarUsuario(Usuario u) { usuarios.add(u); }
    public List<Usuario> getUsuarios() { return Collections.unmodifiableList(usuarios); }
    public Usuario buscarUsuarioPorLogin(String login) {
        if (login == null) {
            return null;
        }
        String alvo = login.trim().toLowerCase();
        return usuarios.stream().filter(u -> u.getLogin().equals(alvo)).findFirst().orElse(null);
    }

    public void adicionarMatricula(Matricula m) { matriculas.add(m); }
    public List<Matricula> getMatriculas() { return Collections.unmodifiableList(matriculas); }
    public Matricula buscarMatriculaPorId(int id) {
        return matriculas.stream().filter(m -> m.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Matrícula #" + id + " não encontrada."));
    }

    public void adicionarAula(Aula a) { aulas.add(a); }
    public boolean removerAula(Aula a) { return aulas.remove(a); }
    public List<Aula> getAulas() { return Collections.unmodifiableList(aulas); }
    public Aula buscarAulaPorId(int id) {
        return aulas.stream().filter(a -> a.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Aula #" + id + " não encontrada."));
    }

    public void adicionarAvaliacao(AvaliacaoFisica av) { avaliacoes.add(av); }
    public List<AvaliacaoFisica> getAvaliacoes() { return Collections.unmodifiableList(avaliacoes); }

    public void adicionarFicha(FichaTreino f) { fichas.add(f); }
    public List<FichaTreino> getFichas() { return Collections.unmodifiableList(fichas); }

    // ---------- persistência: salvar ----------

    public void salvarTudo() {
        salvarAlunos();
        salvarInstrutores();
        salvarPlanos();
        salvarModalidades();
        salvarEquipamentos();
        salvarUsuarios();
        salvarMatriculasPagamentosCheckIns();
        salvarAulasEReservas();
        salvarAvaliacoes();
        salvarFichas();
    }

    private void salvarAlunos() {
        List<String> linhas = new ArrayList<>();
        for (Aluno a : alunos) {
            linhas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(a.getId()),
                    a.getNome(),
                    a.getCpf(),
                    a.getDataNascimento().toString(),
                    nuloParaVazio(a.getObjetivo()),
                    nuloParaVazio(a.getNomeResponsavel()),
                    String.valueOf(a.getFaltasConsecutivas()),
                    a.getBloqueadoAte() == null ? "" : a.getBloqueadoAte().toString()
            ));
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("alunos.txt"),
                "id;nome;cpf;dataNascimento;objetivo;nomeResponsavel;faltasConsecutivas;bloqueadoAte", linhas);
    }

    private void salvarInstrutores() {
        List<String> linhas = new ArrayList<>();
        for (Instrutor i : instrutores) {
            linhas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(i.getId()),
                    i.getNome(),
                    i.getCpf(),
                    i.getDataNascimento().toString(),
                    i.getCref(),
                    nuloParaVazio(i.getEspecialidade())
            ));
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("instrutores.txt"),
                "id;nome;cpf;dataNascimento;cref;especialidade", linhas);
    }

    private void salvarPlanos() {
        List<String> linhas = new ArrayList<>();
        for (Plano p : planos) {
            if (p instanceof PlanoMensal pm) {
                linhas.add(ArquivoTextoUtil.juntar(
                        "MENSAL", String.valueOf(pm.getId()), pm.getNome(),
                        String.valueOf(pm.getValorBase()), String.valueOf(pm.getDiaVencimento()), ""
                ));
            } else if (p instanceof PlanoAnual pa) {
                linhas.add(ArquivoTextoUtil.juntar(
                        "ANUAL", String.valueOf(pa.getId()), pa.getNome(),
                        String.valueOf(pa.getValorBase()), String.valueOf(pa.getMesesFidelidade()),
                        String.valueOf(pa.getPercentualMulta())
                ));
            } else if (p instanceof PlanoDiario pd) {
                linhas.add(ArquivoTextoUtil.juntar(
                        "DIARIO", String.valueOf(pd.getId()), pd.getNome(),
                        String.valueOf(pd.getValorBase()), pd.getDataValidade().toString(), ""
                ));
            }
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("planos.txt"),
                "tipo;id;nome;valorBase;extra1;extra2", linhas);
    }

    private void salvarModalidades() {
        List<String> linhas = new ArrayList<>();
        for (Modalidade m : modalidades) {
            linhas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(m.getId()), m.getNome(), nuloParaVazio(m.getDescricao())
            ));
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("modalidades.txt"),
                "id;nome;descricao", linhas);
    }

    private void salvarEquipamentos() {
        List<String> linhas = new ArrayList<>();
        for (Equipamento e : equipamentos) {
            linhas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(e.getId()), e.getNome(), String.valueOf(e.isEmManutencao())
            ));
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("equipamentos.txt"),
                "id;nome;emManutencao", linhas);
    }

    private void salvarUsuarios() {
        List<String> linhas = new ArrayList<>();
        for (Usuario u : usuarios) {
            linhas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(u.getId()),
                    u.getLogin(),
                    u.getSenhaHash(),
                    u.getPerfil().name(),
                    u.getInstrutor() == null ? "" : String.valueOf(u.getInstrutor().getId())
            ));
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("usuarios.txt"),
                "id;login;senhaHash;perfil;instrutorId", linhas);
    }

    private void salvarMatriculasPagamentosCheckIns() {
        List<String> linhasMat = new ArrayList<>();
        List<String> linhasPag = new ArrayList<>();
        List<String> linhasChk = new ArrayList<>();

        for (Matricula m : matriculas) {
            linhasMat.add(ArquivoTextoUtil.juntar(
                    String.valueOf(m.getId()),
                    String.valueOf(m.getAluno().getId()),
                    String.valueOf(m.getPlano().getId()),
                    m.getDataInicio().toString(),
                    m.getDataUltimoTrancamento() == null ? "" : m.getDataUltimoTrancamento().toString(),
                    m.getSituacao().name()
            ));
            for (Pagamento p : m.getPagamentos()) {
                linhasPag.add(ArquivoTextoUtil.juntar(
                        String.valueOf(p.getId()),
                        String.valueOf(m.getId()),
                        p.getMesReferencia().toString(),
                        String.valueOf(p.getValor()),
                        p.getDataVencimento().toString(),
                        p.getDataPagamento() == null ? "" : p.getDataPagamento().toString(),
                        String.valueOf(p.getJurosCobrados())
                ));
            }
            for (CheckIn c : m.getCheckIns()) {
                linhasChk.add(ArquivoTextoUtil.juntar(
                        String.valueOf(c.getId()),
                        String.valueOf(m.getId()),
                        c.getDataHora().toString()
                ));
            }
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("matriculas.txt"),
                "id;alunoId;planoId;dataInicio;dataUltimoTrancamento;situacao", linhasMat);
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("pagamentos.txt"),
                "id;matriculaId;mesReferencia;valor;dataVencimento;dataPagamento;jurosCobrados", linhasPag);
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("checkins.txt"),
                "id;matriculaId;dataHora", linhasChk);
    }

    private void salvarAulasEReservas() {
        List<String> linhasAulas = new ArrayList<>();
        List<String> linhasReservas = new ArrayList<>();
        for (Aula a : aulas) {
            if (a instanceof AulaColetiva ac) {
                linhasAulas.add(ArquivoTextoUtil.juntar(
                        "COLETIVA", String.valueOf(ac.getId()),
                        String.valueOf(ac.getModalidade().getId()),
                        String.valueOf(ac.getInstrutor().getId()),
                        ac.getDataHora().toString(),
                        String.valueOf(ac.getCapacidadeMaxima()),
                        String.valueOf(ac.getVersao())
                ));
            } else if (a instanceof AulaPersonal ap) {
                linhasAulas.add(ArquivoTextoUtil.juntar(
                        "PERSONAL", String.valueOf(ap.getId()),
                        String.valueOf(ap.getModalidade().getId()),
                        String.valueOf(ap.getInstrutor().getId()),
                        ap.getDataHora().toString(),
                        String.valueOf(ap.getDuracaoMinutos()),
                        ""
                ));
            }
            for (Reserva r : a.getReservas()) {
                linhasReservas.add(ArquivoTextoUtil.juntar(
                        String.valueOf(r.getId()),
                        String.valueOf(a.getId()),
                        String.valueOf(r.getAluno().getId()),
                        r.getDataReserva().toString(),
                        r.getStatus().name()
                ));
            }
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("aulas.txt"),
                "tipo;id;modalidadeId;instrutorId;dataHora;param1;param2", linhasAulas);
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("reservas.txt"),
                "id;aulaId;alunoId;dataReserva;status", linhasReservas);
    }

    private void salvarAvaliacoes() {
        List<String> linhas = new ArrayList<>();
        for (AvaliacaoFisica av : avaliacoes) {
            linhas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(av.getId()),
                    String.valueOf(av.getAluno().getId()),
                    String.valueOf(av.getInstrutor().getId()),
                    av.getData().toString(),
                    String.valueOf(av.getPeso()),
                    String.valueOf(av.getAltura()),
                    String.valueOf(av.getPercentualGordura())
            ));
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("avaliacoes.txt"),
                "id;alunoId;instrutorId;data;peso;altura;percentualGordura", linhas);
    }

    private void salvarFichas() {
        List<String> linhasFichas = new ArrayList<>();
        List<String> linhasExercicios = new ArrayList<>();
        for (FichaTreino f : fichas) {
            linhasFichas.add(ArquivoTextoUtil.juntar(
                    String.valueOf(f.getId()),
                    String.valueOf(f.getAluno().getId()),
                    String.valueOf(f.getInstrutor().getId()),
                    f.getDataCriacao().toString(),
                    String.valueOf(f.isAtiva())
            ));
            for (Exercicio ex : f.getExercicios()) {
                linhasExercicios.add(ArquivoTextoUtil.juntar(
                        String.valueOf(f.getId()),
                        ex.getNome(),
                        String.valueOf(ex.getSeries()),
                        String.valueOf(ex.getRepeticoes()),
                        ex.getEquipamento() == null ? "" : String.valueOf(ex.getEquipamento().getId())
                ));
            }
        }
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("fichas.txt"),
                "id;alunoId;instrutorId;dataCriacao;ativa", linhasFichas);
        ArquivoTextoUtil.escreverAtomico(diretorio.resolve("exercicios.txt"),
                "fichaId;nome;series;repeticoes;equipamentoId", linhasExercicios);
    }

    // ---------- persistência: carregar ----------

    public void carregarTudo() {
        limparMemoria();

        Map<Integer, Aluno> mapAlunos = carregarAlunos();
        Map<Integer, Instrutor> mapInstrutores = carregarInstrutores();
        Map<Integer, Plano> mapPlanos = carregarPlanos();
        Map<Integer, Modalidade> mapModalidades = carregarModalidades();
        Map<Integer, Equipamento> mapEquipamentos = carregarEquipamentos();
        carregarUsuarios(mapInstrutores);
        Map<Integer, Matricula> mapMatriculas = carregarMatriculas(mapAlunos, mapPlanos);
        carregarPagamentos(mapMatriculas);
        carregarCheckIns(mapMatriculas);
        Map<Integer, Aula> mapAulas = carregarAulas(mapModalidades, mapInstrutores);
        carregarReservas(mapAulas, mapAlunos);
        carregarAvaliacoes(mapAlunos, mapInstrutores);
        Map<Integer, FichaTreino> mapFichas = carregarFichas(mapAlunos, mapInstrutores);
        carregarExercicios(mapFichas, mapEquipamentos);
    }

    private void limparMemoria() {
        alunos.clear();
        instrutores.clear();
        planos.clear();
        modalidades.clear();
        equipamentos.clear();
        usuarios.clear();
        matriculas.clear();
        aulas.clear();
        avaliacoes.clear();
        fichas.clear();
        proxIdAluno = 1;
        proxIdInstrutor = 1;
        proxIdPlano = 1;
        proxIdModalidade = 1;
        proxIdEquipamento = 1;
        proxIdUsuario = 1;
        proxIdMatricula = 1;
        proxIdAula = 1;
        proxIdAvaliacao = 1;
        proxIdFicha = 1;
    }

    private Map<Integer, Aluno> carregarAlunos() {
        Map<Integer, Aluno> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("alunos.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            LocalDate bloqueadoAte = c.get(7).isEmpty() ? null : LocalDate.parse(c.get(7));
            Aluno a = Aluno.restaurar(id, c.get(1), c.get(2), LocalDate.parse(c.get(3)),
                    vazioParaNulo(c.get(4)), vazioParaNulo(c.get(5)),
                    Integer.parseInt(c.get(6)), bloqueadoAte);
            alunos.add(a);
            map.put(id, a);
            proxIdAluno = Math.max(proxIdAluno, id + 1);
        }
        return map;
    }

    private Map<Integer, Instrutor> carregarInstrutores() {
        Map<Integer, Instrutor> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("instrutores.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Instrutor i = new Instrutor(id, c.get(1), c.get(2), LocalDate.parse(c.get(3)),
                    c.get(4), vazioParaNulo(c.get(5)));
            instrutores.add(i);
            map.put(id, i);
            proxIdInstrutor = Math.max(proxIdInstrutor, id + 1);
        }
        return map;
    }

    private Map<Integer, Plano> carregarPlanos() {
        Map<Integer, Plano> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("planos.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            String tipo = c.get(0);
            int id = Integer.parseInt(c.get(1));
            String nome = c.get(2);
            double valorBase = Double.parseDouble(c.get(3));
            Plano p;
            switch (tipo) {
                case "MENSAL":
                    p = new PlanoMensal(id, nome, valorBase, Integer.parseInt(c.get(4)));
                    break;
                case "ANUAL":
                    p = new PlanoAnual(id, nome, valorBase, Integer.parseInt(c.get(4)), Double.parseDouble(c.get(5)));
                    break;
                case "DIARIO":
                    p = new PlanoDiario(id, nome, valorBase, LocalDate.parse(c.get(4)));
                    break;
                default:
                    continue;
            }
            planos.add(p);
            map.put(id, p);
            proxIdPlano = Math.max(proxIdPlano, id + 1);
        }
        return map;
    }

    private Map<Integer, Modalidade> carregarModalidades() {
        Map<Integer, Modalidade> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("modalidades.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Modalidade m = new Modalidade(id, c.get(1), vazioParaNulo(c.get(2)));
            modalidades.add(m);
            map.put(id, m);
            proxIdModalidade = Math.max(proxIdModalidade, id + 1);
        }
        return map;
    }

    private Map<Integer, Equipamento> carregarEquipamentos() {
        Map<Integer, Equipamento> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("equipamentos.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Equipamento e = Equipamento.restaurar(id, c.get(1), Boolean.parseBoolean(c.get(2)));
            equipamentos.add(e);
            map.put(id, e);
            proxIdEquipamento = Math.max(proxIdEquipamento, id + 1);
        }
        return map;
    }

    private void carregarUsuarios(Map<Integer, Instrutor> mapInstrutores) {
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("usuarios.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Instrutor inst = c.get(4).isEmpty() ? null : mapInstrutores.get(Integer.parseInt(c.get(4)));
            Usuario u = Usuario.restaurar(id, c.get(1), c.get(2), Perfil.valueOf(c.get(3)), inst);
            usuarios.add(u);
            proxIdUsuario = Math.max(proxIdUsuario, id + 1);
        }
    }

    private Map<Integer, Matricula> carregarMatriculas(Map<Integer, Aluno> mapAlunos, Map<Integer, Plano> mapPlanos) {
        Map<Integer, Matricula> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("matriculas.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Aluno aluno = mapAlunos.get(Integer.parseInt(c.get(1)));
            Plano plano = mapPlanos.get(Integer.parseInt(c.get(2)));
            if (aluno == null || plano == null) {
                continue;
            }
            LocalDate dataTranc = c.get(4).isEmpty() ? null : LocalDate.parse(c.get(4));
            Matricula m = Matricula.restaurar(id, aluno, plano, LocalDate.parse(c.get(3)),
                    dataTranc, SituacaoMatricula.valueOf(c.get(5)));
            matriculas.add(m);
            map.put(id, m);
            proxIdMatricula = Math.max(proxIdMatricula, id + 1);
        }
        return map;
    }

    private void carregarPagamentos(Map<Integer, Matricula> mapMatriculas) {
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("pagamentos.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            Matricula m = mapMatriculas.get(Integer.parseInt(c.get(1)));
            if (m == null) {
                continue;
            }
            LocalDate dataPag = c.get(5).isEmpty() ? null : LocalDate.parse(c.get(5));
            m.restaurarPagamento(
                    Integer.parseInt(c.get(0)),
                    YearMonth.parse(c.get(2)),
                    Double.parseDouble(c.get(3)),
                    LocalDate.parse(c.get(4)),
                    dataPag,
                    Double.parseDouble(c.get(6))
            );
        }
    }

    private void carregarCheckIns(Map<Integer, Matricula> mapMatriculas) {
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("checkins.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            Matricula m = mapMatriculas.get(Integer.parseInt(c.get(1)));
            if (m == null) {
                continue;
            }
            m.restaurarCheckIn(Integer.parseInt(c.get(0)), LocalDateTime.parse(c.get(2)));
        }
    }

    private Map<Integer, Aula> carregarAulas(Map<Integer, Modalidade> mapModalidades, Map<Integer, Instrutor> mapInstrutores) {
        Map<Integer, Aula> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("aulas.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            String tipo = c.get(0);
            int id = Integer.parseInt(c.get(1));
            Modalidade mod = mapModalidades.get(Integer.parseInt(c.get(2)));
            Instrutor inst = mapInstrutores.get(Integer.parseInt(c.get(3)));
            if (mod == null || inst == null) {
                continue;
            }
            LocalDateTime dataHora = LocalDateTime.parse(c.get(4));
            Aula aula;
            if ("COLETIVA".equals(tipo)) {
                aula = AulaColetiva.restaurar(id, mod, inst, dataHora,
                        Integer.parseInt(c.get(5)), Integer.parseInt(c.get(6)));
            } else if ("PERSONAL".equals(tipo)) {
                aula = AulaPersonal.restaurar(id, mod, inst, dataHora, Integer.parseInt(c.get(5)));
            } else {
                continue;
            }
            aulas.add(aula);
            map.put(id, aula);
            proxIdAula = Math.max(proxIdAula, id + 1);
        }
        return map;
    }

    private void carregarReservas(Map<Integer, Aula> mapAulas, Map<Integer, Aluno> mapAlunos) {
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("reservas.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Aula aula = mapAulas.get(Integer.parseInt(c.get(1)));
            Aluno aluno = mapAlunos.get(Integer.parseInt(c.get(2)));
            if (aula == null || aluno == null) {
                continue;
            }
            LocalDateTime dataReserva = LocalDateTime.parse(c.get(3));
            StatusReserva status = StatusReserva.valueOf(c.get(4));
            if (aula instanceof AulaColetiva ac) {
                ac.restaurarReserva(id, aluno, dataReserva, status);
            } else if (aula instanceof AulaPersonal ap) {
                ap.restaurarReserva(id, aluno, dataReserva, status);
            }
        }
    }

    private void carregarAvaliacoes(Map<Integer, Aluno> mapAlunos, Map<Integer, Instrutor> mapInstrutores) {
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("avaliacoes.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Aluno aluno = mapAlunos.get(Integer.parseInt(c.get(1)));
            Instrutor inst = mapInstrutores.get(Integer.parseInt(c.get(2)));
            if (aluno == null || inst == null) {
                continue;
            }
            AvaliacaoFisica av = new AvaliacaoFisica(id, aluno, inst, LocalDate.parse(c.get(3)),
                    Double.parseDouble(c.get(4)), Double.parseDouble(c.get(5)), Double.parseDouble(c.get(6)));
            avaliacoes.add(av);
            proxIdAvaliacao = Math.max(proxIdAvaliacao, id + 1);
        }
    }

    private Map<Integer, FichaTreino> carregarFichas(Map<Integer, Aluno> mapAlunos, Map<Integer, Instrutor> mapInstrutores) {
        Map<Integer, FichaTreino> map = new HashMap<>();
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("fichas.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            int id = Integer.parseInt(c.get(0));
            Aluno aluno = mapAlunos.get(Integer.parseInt(c.get(1)));
            Instrutor inst = mapInstrutores.get(Integer.parseInt(c.get(2)));
            if (aluno == null || inst == null) {
                continue;
            }
            FichaTreino f = FichaTreino.restaurar(id, aluno, inst, LocalDate.parse(c.get(3)), Boolean.parseBoolean(c.get(4)));
            fichas.add(f);
            map.put(id, f);
            proxIdFicha = Math.max(proxIdFicha, id + 1);
        }
        return map;
    }

    private void carregarExercicios(Map<Integer, FichaTreino> mapFichas, Map<Integer, Equipamento> mapEquipamentos) {
        for (String linha : ArquivoTextoUtil.lerLinhas(diretorio.resolve("exercicios.txt"))) {
            List<String> c = ArquivoTextoUtil.separar(linha);
            FichaTreino ficha = mapFichas.get(Integer.parseInt(c.get(0)));
            if (ficha == null) {
                continue;
            }
            Equipamento eq = c.get(4).isEmpty() ? null : mapEquipamentos.get(Integer.parseInt(c.get(4)));
            Exercicio ex = Exercicio.restaurar(c.get(1), Integer.parseInt(c.get(2)), Integer.parseInt(c.get(3)), eq);
            ficha.restaurarExercicio(ex);
        }
    }

    // ---------- carga inicial de demonstração ----------

    /** Cria dados iniciais realistas quando a aplicação é executada pela primeira vez. */
    public void inicializarDadosPadraoSeVazio() {
        if (existeBaseSalva()) {
            carregarTudo();
            return;
        }
        limparMemoria();

        LocalDate hoje = LocalDate.now();

        Instrutor inst1 = new Instrutor(proximoIdInstrutor(), "Carlos Mendes", "11122233344",
                LocalDate.of(1990, 5, 14), "CREF-012345-G/RN", "Musculação e Funcional");
        Instrutor inst2 = new Instrutor(proximoIdInstrutor(), "Mariana Costa", "22233344455",
                LocalDate.of(1993, 9, 22), "CREF-067890-G/RN", "Spinning e Pilates");
        instrutores.add(inst1);
        instrutores.add(inst2);

        usuarios.add(new Usuario(proximoIdUsuario(), "admin", "admin123", Perfil.ADMIN, null));
        usuarios.add(new Usuario(proximoIdUsuario(), "recepcao", "recep123", Perfil.RECEPCIONISTA, null));
        usuarios.add(new Usuario(proximoIdUsuario(), "instrutor", "inst123", Perfil.INSTRUTOR, inst1));

        Plano pMensal = new PlanoMensal(proximoIdPlano(), "Mensal Padrão", 120.0, 10);
        Plano pAnual = new PlanoAnual(proximoIdPlano(), "Anual Fidelidade", 120.0, 12, 30.0);
        Plano pDiario = new PlanoDiario(proximoIdPlano(), "Diária Avulsa", 25.0, hoje);
        planos.add(pMensal);
        planos.add(pAnual);
        planos.add(pDiario);

        Modalidade modSpin = new Modalidade(proximoIdModalidade(), "Spinning", "Ciclismo indoor de alta intensidade");
        Modalidade modFunc = new Modalidade(proximoIdModalidade(), "Funcional", "Circuito metabólico e força");
        Modalidade modMusc = new Modalidade(proximoIdModalidade(), "Personal Musculação", "Treino individualizado");
        modalidades.add(modSpin);
        modalidades.add(modFunc);
        modalidades.add(modMusc);

        Equipamento eq1 = new Equipamento(proximoIdEquipamento(), "Supino Reto");
        Equipamento eq2 = new Equipamento(proximoIdEquipamento(), "Leg Press 45");
        Equipamento eq3 = new Equipamento(proximoIdEquipamento(), "Puxada Alta");
        Equipamento eq4 = new Equipamento(proximoIdEquipamento(), "Esteira Ergométrica 01");
        equipamentos.add(eq1);
        equipamentos.add(eq2);
        equipamentos.add(eq3);
        equipamentos.add(eq4);

        Aluno al1 = new Aluno(proximoIdAluno(), "Ana Beatriz Lima", "33344455566",
                LocalDate.of(1999, 3, 10), "Hipertrofia", null);
        Aluno al2 = new Aluno(proximoIdAluno(), "Lucas Oliveira", "44455566677",
                LocalDate.of(2001, 11, 5), "Condicionamento", null);
        Aluno al3 = new Aluno(proximoIdAluno(), "Pedro Henrique", "55566677788",
                hoje.minusYears(16), "Emagrecimento", "Fernanda Henrique");
        alunos.add(al1);
        alunos.add(al2);
        alunos.add(al3);

        Matricula m1 = new Matricula(proximoIdMatricula(), al1, pAnual, hoje.minusMonths(2));
        m1.gerarMensalidade(YearMonth.from(hoje));
        m1.registrarPagamento(YearMonth.from(hoje), hoje);
        matriculas.add(m1);

        Matricula m2 = new Matricula(proximoIdMatricula(), al2, pMensal, hoje.minusMonths(2));
        m2.gerarMensalidade(YearMonth.from(hoje).minusMonths(2));
        matriculas.add(m2);

        Matricula m3 = new Matricula(proximoIdMatricula(), al3, pDiario, hoje);
        matriculas.add(m3);

        AulaColetiva aulaColetiva = new AulaColetiva(
                proximoIdAula(), modSpin, inst2, LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0), 2);
        aulaColetiva.reservar(al1, m1);
        aulas.add(aulaColetiva);

        AulaPersonal aulaPersonal = new AulaPersonal(
                proximoIdAula(), modMusc, inst1, LocalDateTime.now().plusDays(1).plusHours(2).withMinute(0).withSecond(0).withNano(0), 60);
        aulas.add(aulaPersonal);

        AvaliacaoFisica av1 = new AvaliacaoFisica(
                proximoIdAvaliacao(), al1, inst1, hoje.minusDays(15), 62.5, 1.66, 22.0);
        avaliacoes.add(av1);

        FichaTreino ficha1 = new FichaTreino(proximoIdFicha(), al1, inst1, hoje.minusDays(10));
        ficha1.adicionarExercicio(new Exercicio("Supino com Barra", 4, 10, eq1));
        ficha1.adicionarExercicio(new Exercicio("Leg Press", 4, 12, eq2));
        ficha1.adicionarExercicio(new Exercicio("Abdominal Prancha", 3, 45, null));
        fichas.add(ficha1);

        salvarTudo();
    }

    private static String nuloParaVazio(String s) {
        return s == null ? "" : s;
    }

    private static String vazioParaNulo(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }
}
