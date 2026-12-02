package academia.model;

import academia.enums.Perfil;
import academia.enums.Permissao;
import academia.exception.ValidacaoException;
import academia.security.HashUtil;

/** Conta de acesso ao sistema com autenticação por hash e autorização por perfil. */
public class Usuario {
    private int id;
    private String login;
    private String senhaHash;
    private Perfil perfil;
    private Instrutor instrutor;

    public Usuario(int id, String login, String senhaTextoPlano, Perfil perfil, Instrutor instrutor) {
        if (login == null || login.isBlank()) {
            throw new ValidacaoException("Login é obrigatório.");
        }
        if (senhaTextoPlano == null || senhaTextoPlano.length() < 4) {
            throw new ValidacaoException("Senha deve ter pelo menos 4 caracteres.");
        }
        if (perfil == null) {
            throw new ValidacaoException("Perfil é obrigatório.");
        }
        this.id = id;
        this.login = login.trim().toLowerCase();
        this.senhaHash = HashUtil.sha256(senhaTextoPlano);
        this.perfil = perfil;
        this.instrutor = instrutor;
    }

    private Usuario(int id, String login, String senhaHash, Perfil perfil, Instrutor instrutor, boolean jaHasheada) {
        this.id = id;
        this.login = login;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.instrutor = instrutor;
    }

    public static Usuario restaurar(int id, String login, String senhaHash, Perfil perfil, Instrutor instrutor) {
        return new Usuario(id, login, senhaHash, perfil, instrutor, true);
    }

    public boolean autenticar(String senha) {
        if (senha == null) {
            return false;
        }
        return senhaHash.equals(HashUtil.sha256(senha));
    }

    public boolean temPermissao(Permissao permissao) {
        return permissao != null && perfil.temPermissao(permissao);
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getSenhaHash() { return senhaHash; }
    public Perfil getPerfil() { return perfil; }
    public Instrutor getInstrutor() { return instrutor; }
}
