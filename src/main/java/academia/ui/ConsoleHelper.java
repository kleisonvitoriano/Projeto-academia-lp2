package academia.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Utilitário de leitura segura e formatação no terminal. */
public class ConsoleHelper {
    public static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FMT_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter FMT_MES = DateTimeFormatter.ofPattern("MM/yyyy");

    private final Scanner scanner;

    public ConsoleHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String lerTexto(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String lerTextoOpcional(String prompt) {
        System.out.print(prompt);
        String s = scanner.nextLine().trim();
        return s.isEmpty() ? null : s;
    }

    public int lerInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número inteiro válido.");
            }
        }
    }

    public Integer lerIntOpcional(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            if (linha.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número inteiro ou deixe em branco.");
            }
        }
    }

    public double lerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.println("  Digite um valor numérico válido (ex: 120.50).");
            }
        }
    }

    public LocalDate lerData(String prompt, LocalDate padraoSeVazio) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            if (linha.isEmpty() && padraoSeVazio != null) {
                return padraoSeVazio;
            }
            try {
                if (linha.contains("/")) {
                    return LocalDate.parse(linha, FMT_DATA);
                }
                return LocalDate.parse(linha);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use dd/MM/yyyy (ex: 15/08/2000).");
            }
        }
    }

    public LocalDateTime lerDataHora(String prompt, LocalDateTime padraoSeVazio) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            if (linha.isEmpty() && padraoSeVazio != null) {
                return padraoSeVazio;
            }
            try {
                if (linha.contains("/")) {
                    return LocalDateTime.parse(linha, FMT_DATA_HORA);
                }
                return LocalDateTime.parse(linha);
            } catch (DateTimeParseException e) {
                System.out.println("  Data/hora inválida. Use dd/MM/yyyy HH:mm (ex: 10/12/2026 18:00).");
            }
        }
    }

    public YearMonth lerMesAno(String prompt, YearMonth padraoSeVazio) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            if (linha.isEmpty() && padraoSeVazio != null) {
                return padraoSeVazio;
            }
            try {
                if (linha.contains("/")) {
                    return YearMonth.parse(linha, FMT_MES);
                }
                return YearMonth.parse(linha);
            } catch (DateTimeParseException e) {
                System.out.println("  Mês/ano inválido. Use MM/yyyy (ex: 12/2026).");
            }
        }
    }

    public void titulo(String texto) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  " + texto);
        System.out.println("============================================================");
    }

    public void erro(String msg) {
        System.out.println("  [ERRO] " + msg);
    }

    public void sucesso(String msg) {
        System.out.println("  [OK] " + msg);
    }
}
