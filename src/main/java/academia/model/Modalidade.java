package academia.model;

import academia.exception.ValidacaoException;

public class Modalidade {
    private int id;
    private String nome;
    private String descricao;

    public Modalidade(int id, String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome da modalidade é obrigatório.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.descricao = descricao;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome da modalidade é obrigatório.");
        }
        this.nome = nome.trim();
    }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
