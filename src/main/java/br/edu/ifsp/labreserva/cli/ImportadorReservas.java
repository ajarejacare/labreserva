package br.edu.ifsp.labreserva.cli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.util.ConexaoFactory;

/**
 * Importador de reservas do semestre (L05). Roda FORA do Tomcat, com main().
 *
 * Como funciona:
 *   1. lê o CSV;
 *   2. entra no sistema com e-mail e senha de um ADMINISTRADOR (mesmo AuthService da web);
 *   3. para cada linha cria a reserva pela MESMA operação de serviço usada pela web
 *      (ReservaService.reservar, ou reservarRecorrente quando há semanas);
 *   4. mostra OK ou o motivo do erro de cada linha e CONTINUA nas próximas.
 *
 * Formato do CSV (separador ';' ou ','; a primeira linha é o cabeçalho):
 *   email;laboratorio;data;inicio;fim;participantes;finalidade;semanas
 *   professor@ifsp.edu.br;LAB-01;2026-12-14;08:00;10:00;20;Aula de Java;4
 *
 * - email: dono da reserva (as regras do perfil dele se aplicam: aluno gera PENDENTE...)
 * - laboratorio: código do laboratório (LAB-01)
 * - semanas: opcional; de 2 a 8 cria uma reserva recorrente
 *
 * Conexão com o banco: fora do Tomcat não há JNDI, então o programa monta o seu
 * próprio DataSource (FonteDeDadosSimples) e o entrega à ConexaoFactory.
 *
 * Uso:
 *   --csv arquivo.csv --email admin@ifsp.edu.br --senha ******
 *   --db-url jdbc:mysql://localhost:3306/labreserva --db-usuario root --db-senha ******
 * Cada opção também pode vir de variável de ambiente (veja o README):
 *   LABRESERVA_ADMIN_EMAIL, LABRESERVA_ADMIN_SENHA, LABRESERVA_DB_URL,
 *   LABRESERVA_DB_USUARIO, LABRESERVA_DB_SENHA
 */
public class ImportadorReservas {

    private final AuthService authService = new AuthServiceImpl();
    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();
    private final ReservaService reservaService = new ReservaServiceImpl();

    public static void main(String[] args) {
        Map<String, String> opcoes = lerOpcoes(args);

        String csv = opcao(opcoes, "csv", null);
        String email = opcao(opcoes, "email", "LABRESERVA_ADMIN_EMAIL");
        String senha = opcao(opcoes, "senha", "LABRESERVA_ADMIN_SENHA");
        String dbUrl = opcao(opcoes, "db-url", "LABRESERVA_DB_URL");
        String dbUsuario = opcao(opcoes, "db-usuario", "LABRESERVA_DB_USUARIO");
        String dbSenha = opcao(opcoes, "db-senha", "LABRESERVA_DB_SENHA");

        if (csv == null || email == null || senha == null || dbUrl == null || dbUsuario == null) {
            System.err.println("Uso: --csv <arquivo> --email <admin> --senha <senha> "
                    + "--db-url <jdbc:...> --db-usuario <usuario> [--db-senha <senha>]");
            System.err.println("(opções também aceitas por variáveis de ambiente; veja o README)");
            System.exit(2);
        }

        // Fora do Tomcat: entrega o DataSource próprio para os serviços usarem.
        ConexaoFactory.configurar(new FonteDeDadosSimples(dbUrl, dbUsuario, dbSenha == null ? "" : dbSenha));

        int codigo = new ImportadorReservas().importar(Paths.get(csv), email, senha);
        System.exit(codigo);
    }

    /** @return 0 se tudo foi importado, 1 se alguma linha falhou, 2 se nem começou */
    int importar(Path arquivo, String emailAdmin, String senhaAdmin) {
        UsuarioSessao admin;
        try {
            admin = authService.autenticar(emailAdmin, senhaAdmin);
        } catch (AplicacaoException e) {
            System.err.println("Login do administrador falhou: " + e.getMessage());
            return 2;
        } catch (RuntimeException e) {
            System.err.println("Não foi possível acessar o banco: " + causaRaiz(e));
            return 2;
        }

        if (!admin.isAdmin()) {
            System.err.println("O usuário " + emailAdmin + " não é administrador.");
            return 2;
        }

        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Não foi possível ler o CSV: " + e.getMessage());
            return 2;
        }

        int ok = 0;
        int erros = 0;

        // linhas.get(0) é o cabeçalho; os números mostrados são os do arquivo (começam em 1).
        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            int numero = i + 1;

            if (linha.isBlank()) {
                continue;
            }

            try {
                String resultado = importarLinha(admin, linha);
                System.out.println("Linha " + numero + ": OK - " + resultado);
                ok++;
            } catch (AplicacaoException | IllegalArgumentException e) {
                System.out.println("Linha " + numero + ": ERRO - " + e.getMessage());
                erros++;
            } catch (RuntimeException e) {
                // Erro inesperado numa linha não pode derrubar as outras.
                System.out.println("Linha " + numero + ": ERRO inesperado - " + causaRaiz(e));
                erros++;
            }
        }

        System.out.println();
        System.out.println("Resumo: " + ok + " linha(s) importada(s), " + erros + " com erro.");
        return erros == 0 ? 0 : 1;
    }

    /** Cria a(s) reserva(s) de uma linha e devolve um texto curto para o relatório. */
    private String importarLinha(UsuarioSessao admin, String linha) {
        List<String> campos = dividir(linha);

        if (campos.size() < 7) {
            throw new IllegalArgumentException(
                    "esperados 7 campos (email;laboratorio;data;inicio;fim;participantes;finalidade) e veio "
                            + campos.size());
        }

        String emailDono = campos.get(0);
        String codigoLab = campos.get(1);

        Reserva reserva = new Reserva();
        reserva.setData(lerData(campos.get(2)));
        reserva.setHoraInicio(lerHora(campos.get(3), "início"));
        reserva.setHoraFim(lerHora(campos.get(4), "fim"));
        reserva.setParticipantes(lerInteiro(campos.get(5), "participantes"));
        reserva.setFinalidade(campos.get(6));

        int semanas = campos.size() > 7 && !campos.get(7).isBlank()
                ? lerInteiro(campos.get(7), "semanas") : 1;

        // A reserva pertence ao usuário da linha; o admin autorizou a importação.
        UsuarioSessao dono = authService.obterPorEmail(admin, emailDono);
        LaboratorioDTO laboratorio = laboratorioService.buscarPorCodigo(admin, codigoLab);
        reserva.setLaboratorioId(laboratorio.getId());

        if (semanas > 1) {
            int criadas = reservaService.reservarRecorrente(dono, reserva, semanas).size();
            return criadas + " reservas recorrentes de " + dono.getNome() + " em " + laboratorio.getCodigo();
        }

        var criada = reservaService.reservar(dono, reserva);
        return "reserva " + criada.getId() + " (" + criada.getStatus() + ") de "
                + dono.getNome() + " em " + laboratorio.getCodigo();
    }

    // ---------- leitura do CSV e das opções ----------

    /** Separa os campos respeitando aspas ("texto; com separador") e detectando ';' ou ','. */
    static List<String> dividir(String linha) {
        char separador = linha.contains(";") ? ';' : ',';
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);

            if (c == '"') {
                if (entreAspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    atual.append('"'); // "" dentro de aspas = uma aspa
                    i++;
                } else {
                    entreAspas = !entreAspas;
                }
            } else if (c == separador && !entreAspas) {
                campos.add(atual.toString().trim());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString().trim());
        return campos;
    }

    private static LocalDate lerData(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (Exception e) {
            throw new IllegalArgumentException("data inválida '" + texto + "' (use AAAA-MM-DD)");
        }
    }

    private static LocalTime lerHora(String texto, String campo) {
        try {
            return LocalTime.parse(texto);
        } catch (Exception e) {
            throw new IllegalArgumentException("hora de " + campo + " inválida '" + texto + "' (use HH:mm)");
        }
    }

    private static int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " inválido '" + texto + "' (use um número)");
        }
    }

    private static Map<String, String> lerOpcoes(String[] args) {
        Map<String, String> opcoes = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) {
            if (args[i].startsWith("--")) {
                opcoes.put(args[i].substring(2), args[i + 1]);
            }
        }
        return opcoes;
    }

    /** Valor da opção na linha de comando, ou da variável de ambiente, ou null. */
    private static String opcao(Map<String, String> opcoes, String nome, String variavelDeAmbiente) {
        String valor = opcoes.get(nome);
        if (valor == null && variavelDeAmbiente != null) {
            valor = System.getenv(variavelDeAmbiente);
        }
        return valor;
    }

    private static String causaRaiz(Throwable e) {
        Throwable atual = e;
        while (atual.getCause() != null) {
            atual = atual.getCause();
        }
        return atual.getMessage() != null ? atual.getMessage() : atual.toString();
    }
}
