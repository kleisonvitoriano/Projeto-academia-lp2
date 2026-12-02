package academia.service;

import academia.enums.Permissao;
import academia.enums.StatusReserva;
import academia.model.Aula;
import academia.model.AulaColetiva;
import academia.model.AulaPersonal;
import academia.model.CheckIn;
import academia.model.Matricula;
import academia.model.Pagamento;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Gera relatórios gerenciais cruzando múltiplas entidades do domínio. */
public class RelatorioService {
    private final AcademiaRepository repo;
    private final Sessao sessao;

    public RelatorioService(AcademiaRepository repo, Sessao sessao) {
        this.repo = repo;
        this.sessao = sessao;
    }

    public List<String> gerarRelatorioInadimplentes(LocalDate hoje) {
        sessao.exigirPermissao(Permissao.VISUALIZAR_RELATORIOS);
        List<String> linhas = new ArrayList<>();
        for (Matricula m : repo.getMatriculas()) {
            m.atualizarSituacaoPorInadimplencia(hoje);
            for (Pagamento p : m.getPagamentos()) {
                if (p.estaAtrasado(hoje)) {
                    linhas.add(String.format(
                            "Matrícula #%d | Aluno: %s | Situação: %s | Ref: %s | Atraso: %d dia(s) | Base: R$ %.2f | Juros: R$ %.2f | Total: R$ %.2f",
                            m.getId(),
                            m.getAluno().getNome(),
                            m.getSituacao(),
                            p.getMesReferencia(),
                            p.diasDeAtraso(hoje),
                            p.getValor(),
                            p.calcularJuros(hoje),
                            p.calcularTotal(hoje)
                    ));
                }
            }
        }
        repo.salvarTudo();
        return linhas;
    }

    public Map<String, Long> gerarRelatorioFrequencia(LocalDate inicio, LocalDate fim) {
        sessao.exigirPermissao(Permissao.VISUALIZAR_RELATORIOS);
        Map<String, Long> contagem = new LinkedHashMap<>();
        for (Matricula m : repo.getMatriculas()) {
            long qtd = 0;
            for (CheckIn c : m.getCheckIns()) {
                LocalDate dia = c.getDataHora().toLocalDate();
                if (!dia.isBefore(inicio) && !dia.isAfter(fim)) {
                    qtd++;
                }
            }
            if (qtd > 0) {
                String chave = "#" + m.getAluno().getId() + " " + m.getAluno().getNome();
                contagem.merge(chave, qtd, Long::sum);
            }
        }
        return contagem;
    }

    public List<String> gerarRelatorioOcupacaoAulas() {
        sessao.exigirPermissao(Permissao.VISUALIZAR_RELATORIOS);
        List<String> linhas = new ArrayList<>();
        for (Aula a : repo.getAulas()) {
            long confirmadas = a.getReservas().stream()
                    .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA)
                    .count();
            if (a instanceof AulaColetiva ac) {
                linhas.add(String.format(
                        "Aula #%d [COLETIVA] %s | Instrutor: %s | %s | Ocupação: %d/%d | Fila de espera: %d | Versão: %d",
                        ac.getId(), ac.getModalidade().getNome(), ac.getInstrutor().getNome(),
                        ac.getDataHora(), confirmadas, ac.getCapacidadeMaxima(),
                        ac.tamanhoListaEspera(), ac.getVersao()
                ));
            } else if (a instanceof AulaPersonal ap) {
                linhas.add(String.format(
                        "Aula #%d [PERSONAL] %s | Instrutor: %s | %s | Duração: %d min | Status: %s",
                        ap.getId(), ap.getModalidade().getNome(), ap.getInstrutor().getNome(),
                        ap.getDataHora(), ap.getDuracaoMinutos(),
                        ap.estaDisponivel() ? "DISPONÍVEL" : "RESERVADA"
                ));
            }
        }
        return linhas;
    }
}
