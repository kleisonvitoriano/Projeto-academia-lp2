package academia.model;

import academia.exception.EquipamentoIndisponivelException;
import academia.exception.ValidacaoException;

/** Item de uma ficha de treino, podendo utilizar um equipamento opcional (0..1). */
public class Exercicio {
    private String nome;
    private int series;
    private int repeticoes;
    private Equipamento equipamento;

    public Exercicio(String nome, int series, int repeticoes, Equipamento equipamento) {
        this(nome, series, repeticoes, equipamento, true);
    }

    private Exercicio(String nome, int series, int repeticoes,
                      Equipamento equipamento, boolean validarManutencao) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome do exercício é obrigatório.");
        }
        if (series <= 0 || repeticoes <= 0) {
            throw new ValidacaoException("Séries e repetições devem ser maiores que zero.");
        }
        // Regra de negócio: não é permitido prescrever exercício em equipamento em manutenção.
        if (validarManutencao && equipamento != null && equipamento.isEmManutencao()) {
            throw new EquipamentoIndisponivelException(
                    "O equipamento '" + equipamento.getNome() + "' está em manutenção.");
        }
        this.nome = nome.trim();
        this.series = series;
        this.repeticoes = repeticoes;
        this.equipamento = equipamento;
    }

    public static Exercicio restaurar(String nome, int series, int repeticoes, Equipamento equipamento) {
        return new Exercicio(nome, series, repeticoes, equipamento, false);
    }

    public String getNome() { return nome; }
    public int getSeries() { return series; }
    public int getRepeticoes() { return repeticoes; }
    public Equipamento getEquipamento() { return equipamento; }
}
