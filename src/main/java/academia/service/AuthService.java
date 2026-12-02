package academia.service;

import academia.enums.Perfil;
import academia.enums.Permissao;
import academia.exception.AutenticacaoException;
import academia.exception.ValidacaoException;
import academia.model.Instrutor;
import academia.model.Usuario;
import academia.repository.AcademiaRepository;
import academia.security.Sessao;

import java.util.List;

/** Gerencia autenticação, sessão ativa e cadastro de usuários do sistema. */
public class AuthService {
    private final AcademiaRepository repo;
    private final Sessao sessao;

    public AuthService(AcademiaRepository repo, Sessao sessao) {
        this.repo = repo;
        this.sessao = sessao;
    }

    public Usuario autenticar(String login, String senha) {
        Usuario usuario = repo.buscarUsuarioPorLogin(login);
        if (usuario == null || !usuario.autenticar(senha)) {
            throw new AutenticacaoException("Login ou senha inválidos.");
        }
        sessao.login(usuario);
        return usuario;
    }

    public void logout() {
        sessao.logout();
    }

    public Usuario cadastrarUsuario(String login, String senha, Perfil perfil, Integer instrutorId) {
        sessao.exigirPermissao(Permissao.GERENCIAR_USUARIOS);
        if (repo.buscarUsuarioPorLogin(login) != null) {
            throw new ValidacaoException("Já existe um usuário com o login '" + login + "'.");
        }
        Instrutor instrutor = null;
        if (instrutorId != null) {
            instrutor = repo.buscarInstrutorPorId(instrutorId);
            Instrutor alvo = instrutor;
            boolean jaVinculado = repo.getUsuarios().stream()
                    .anyMatch(u -> u.getInstrutor() == alvo);
            if (jaVinculado) {
                throw new ValidacaoException("Este instrutor já está vinculado a outro usuário.");
            }
        }
        Usuario usuario = new Usuario(repo.proximoIdUsuario(), login, senha, perfil, instrutor);
        repo.adicionarUsuario(usuario);
        repo.salvarTudo();
        return usuario;
    }

    public List<Usuario> listarUsuarios() {
        sessao.exigirPermissao(Permissao.GERENCIAR_USUARIOS);
        return repo.getUsuarios();
    }

    public Sessao getSessao() {
        return sessao;
    }
}
