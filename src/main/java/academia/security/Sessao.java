package academia.security;

import academia.enums.Permissao;
import academia.exception.AutenticacaoException;
import academia.exception.PermissaoNegadaException;
import academia.model.Usuario;

/** Mantém o usuário autenticado na sessão atual e valida autorizações. */
public class Sessao {
    private Usuario usuarioLogado;

    public void login(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    public void logout() {
        this.usuarioLogado = null;
    }

    public boolean estaAutenticado() {
        return usuarioLogado != null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public Usuario exigirAutenticado() {
        if (!estaAutenticado()) {
            throw new AutenticacaoException("Nenhum usuário autenticado. Faça login primeiro.");
        }
        return usuarioLogado;
    }

    public void exigirPermissao(Permissao permissao) {
        Usuario usuario = exigirAutenticado();
        if (!usuario.temPermissao(permissao)) {
            throw new PermissaoNegadaException(
                    "Perfil " + usuario.getPerfil() + " não possui permissão para " + permissao + ".");
        }
    }
}
