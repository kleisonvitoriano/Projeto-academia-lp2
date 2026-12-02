package academia.model;

import academia.exception.EquipamentoIndisponivelException;
import academia.exception.ValidacaoException;

/** Aparelho da academia que pode ser usado em exercícios e entrar em manutenção. */
public class Equipamento {
    private int id;
    private String nome;
    private boolean emManutencao;

    public Equipamento(int id, String nome) {
        this.id = id;
        setNome(nome);
        this.emManutencao = false;
    }

    public static Equipamento restaurar(int id, String nome, boolean emManutencao) {
        Equipamento eq = new Equipamento(id, nome);
        eq.emManutencao = emManutencao;
        return eq;
    }

    /** Regra de negócio: equipamento já em manutenção não pode ser enviado novamente. */
    public void enviarParaManutencao() {
        if (emManutencao) {
            throw new EquipamentoIndisponivelException(
                    "Equipamento '" + nome + "' já está em manutenção.");
        }
        emManutencao = true;
    }

    public void liberar() {
        if (!emManutencao) {
            throw new ValidacaoException("Equipamento '" + nome + "' já está liberado.");
        }
        emManutencao = false;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome do equipamento é obrigatório.");
        }
        this.nome = nome.trim();
    }
    public boolean isEmManutencao() { return emManutencao; }
}
