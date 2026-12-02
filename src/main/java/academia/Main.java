package academia;

import academia.repository.AcademiaRepository;
import academia.security.Sessao;
import academia.service.AulaService;
import academia.service.AuthService;
import academia.service.CadastroService;
import academia.service.MatriculaService;
import academia.service.RelatorioService;
import academia.service.TreinoService;
import academia.ui.ConsoleHelper;
import academia.ui.MenuPrincipal;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AcademiaRepository repo = new AcademiaRepository(Path.of("data"));
        repo.inicializarDadosPadraoSeVazio();

        Sessao sessao = new Sessao();
        AuthService authService = new AuthService(repo, sessao);
        CadastroService cadastroService = new CadastroService(repo, sessao);
        MatriculaService matriculaService = new MatriculaService(repo, sessao);
        AulaService aulaService = new AulaService(repo, sessao);
        TreinoService treinoService = new TreinoService(repo, sessao);
        RelatorioService relatorioService = new RelatorioService(repo, sessao);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleHelper console = new ConsoleHelper(scanner);
            MenuPrincipal menu = new MenuPrincipal(
                    console, authService, cadastroService, matriculaService,
                    aulaService, treinoService, relatorioService
            );
            menu.iniciar();
        }
    }
}
