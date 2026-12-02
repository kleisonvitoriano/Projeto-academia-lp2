package academia.repository;

import academia.exception.PersistenciaException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utilitário de leitura/escrita em arquivos de texto UTF-8 separados por ponto e vírgula.
 * Usa gravação atômica via arquivo temporário para evitar corrupção em caso de falha durante a escrita.
 */
final class ArquivoTextoUtil {
    private ArquivoTextoUtil() {}

    static String juntar(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(';');
            }
            sb.append(escapar(campos[i]));
        }
        return sb.toString();
    }

    static List<String> separar(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean escapando = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (escapando) {
                switch (c) {
                    case 'n': atual.append('\n'); break;
                    case 'r': atual.append('\r'); break;
                    case ';': atual.append(';'); break;
                    case '\\': atual.append('\\'); break;
                    default: atual.append(c); break;
                }
                escapando = false;
            } else if (c == '\\') {
                escapando = true;
            } else if (c == ';') {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString());
        return campos;
    }

    private static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(valor.length());
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case ';': sb.append("\\;"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                default: sb.append(c); break;
            }
        }
        return sb.toString();
    }

    static List<String> lerLinhas(Path arquivo) {
        if (!Files.exists(arquivo)) {
            return Collections.emptyList();
        }
        try {
            List<String> todas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            List<String> validas = new ArrayList<>();
            for (String linha : todas) {
                if (!linha.isBlank() && !linha.startsWith("#")) {
                    validas.add(linha);
                }
            }
            return validas;
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao ler arquivo " + arquivo.getFileName() + ": " + e.getMessage());
        }
    }

    /** Escreve primeiro em arquivo .tmp e substitui o destino de forma atômica. */
    static void escreverAtomico(Path destino, String cabecalho, List<String> linhas) {
        try {
            Files.createDirectories(destino.getParent());
            Path temp = destino.resolveSibling(destino.getFileName().toString() + ".tmp");
            List<String> conteudo = new ArrayList<>(linhas.size() + 1);
            conteudo.add("# " + cabecalho);
            conteudo.addAll(linhas);
            Files.write(temp, conteudo, StandardCharsets.UTF_8);
            try {
                Files.move(temp, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar arquivo " + destino.getFileName() + ": " + e.getMessage());
        }
    }
}
