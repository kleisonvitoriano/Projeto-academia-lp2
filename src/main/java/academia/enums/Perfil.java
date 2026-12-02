package academia.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Perfis de acesso do sistema e o conjunto de permissões de cada um. */
public enum Perfil {
    ADMIN(EnumSet.allOf(Permissao.class)),

    RECEPCIONISTA(EnumSet.of(
            Permissao.GERENCIAR_ALUNOS,
            Permissao.GERENCIAR_MATRICULAS,
            Permissao.GERENCIAR_PAGAMENTOS,
            Permissao.REGISTRAR_CHECKIN,
            Permissao.GERENCIAR_RESERVAS,
            Permissao.VISUALIZAR_RELATORIOS
    )),

    INSTRUTOR(EnumSet.of(
            Permissao.GERENCIAR_AULAS,
            Permissao.GERENCIAR_EQUIPAMENTOS,
            Permissao.REALIZAR_AVALIACAO_FISICA,
            Permissao.ELABORAR_FICHA_TREINO,
            Permissao.VISUALIZAR_RELATORIOS
    ));

    private final Set<Permissao> permissoes;

    Perfil(Set<Permissao> permissoes) {
        this.permissoes = Collections.unmodifiableSet(permissoes);
    }

    public boolean temPermissao(Permissao permissao) {
        return permissoes.contains(permissao);
    }

    public Set<Permissao> getPermissoes() {
        return permissoes;
    }
}
