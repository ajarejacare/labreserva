package br.edu.ifsp.labreserva.web.api;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.edu.ifsp.labreserva.dto.ErroDTO;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Front Controller da API: TODA requisição para /api/* passa por aqui.
 *
 * Ele descobre qual Command atende (método HTTP + caminho), executa, escreve o JSON
 * da resposta e traduz qualquer exceção em {"erro": "..."} com o status certo.
 *
 * Para criar um endpoint novo basta uma linha em {@link #registrarRotas()}:
 * o roteamento (o resto desta classe) não muda.
 */
@WebServlet("/api/*")
public class FrontController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Uma entrada da tabela de rotas. */
    private static class Rota {
        final String metodo;
        final Pattern caminho;
        final Command command;
        final boolean temId;

        Rota(String metodo, String modelo, Command command) {
            this.metodo = metodo;
            // "/reservas/{id}" vira a expressão regular "/reservas/(?<id>[0-9]+)"
            this.caminho = Pattern.compile(modelo.replace("{id}", "(?<id>[0-9]{1,18})"));
            this.temId = modelo.contains("{id}");
            this.command = command;
        }
    }

    private final List<Rota> rotas = new ArrayList<>();

    @Override
    public void init() {
        registrarRotas();
    }

    /** A única parte que cresce quando a API ganha endpoints. */
    private void registrarRotas() {
        registrar("POST", "/auth/login", new LoginCommand());
        registrar("POST", "/auth/logout", new LogoutCommand());
        registrar("GET", "/auth/me", new MeCommand());

        registrar("GET", "/laboratorios", new ListarLaboratoriosCommand());
        registrar("POST", "/laboratorios", new CriarLaboratorioCommand());
        registrar("PUT", "/laboratorios/{id}", new AtualizarLaboratorioCommand());

        registrar("GET", "/reservas", new ListarReservasCommand());
        registrar("POST", "/reservas", new CriarReservaCommand());
        registrar("POST", "/reservas/recorrentes", new CriarReservaRecorrenteCommand());
        registrar("DELETE", "/reservas/{id}", new CancelarReservaCommand());
        registrar("PATCH", "/reservas/{id}/aprovar", new AprovarReservaCommand());
        registrar("PATCH", "/reservas/{id}/recusar", new RecusarReservaCommand());

        registrar("GET", "/dashboard", new DashboardCommand());
        registrar("GET", "/publico/agenda", new AgendaPublicaCommand());
    }

    private void registrar(String metodo, String modelo, Command command) {
        rotas.add(new Rota(metodo, modelo, command));
    }

    /**
     * Sobrescrevemos service() (e não doGet/doPost) para tratar todos os métodos
     * HTTP, inclusive PATCH, com a mesma lógica.
     */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Resposta resposta = despachar(request);
            escrever(response, resposta.getStatus(), resposta.getCorpo());

        } catch (AplicacaoException e) {
            escrever(response, e.getStatusHttp(), new ErroDTO(e.getMessage()));

        } catch (RuntimeException e) {
            // Falha inesperada (banco fora do ar, bug...): detalhe só no log do servidor.
            log("Erro inesperado em " + request.getMethod() + " " + request.getRequestURI(), e);
            escrever(response, 500, new ErroDTO("Erro interno do servidor."));
        }
    }

    private Resposta despachar(HttpServletRequest request) {
        String caminho = request.getPathInfo() == null ? "/" : request.getPathInfo();
        if (caminho.length() > 1 && caminho.endsWith("/")) {
            caminho = caminho.substring(0, caminho.length() - 1);
        }

        boolean caminhoExiste = false;

        for (Rota rota : rotas) {
            Matcher m = rota.caminho.matcher(caminho);

            if (!m.matches()) {
                continue;
            }
            caminhoExiste = true;

            if (rota.metodo.equalsIgnoreCase(request.getMethod())) {
                Map<String, String> variaveis = new LinkedHashMap<>();
                if (rota.temId) {
                    variaveis.put("id", m.group("id"));
                }
                return rota.command.executar(new ContextoApi(request, variaveis));
            }
        }

        if (caminhoExiste) {
            return Resposta.erro(405, "Método não permitido para este endereço.");
        }
        return Resposta.erro(404, "Endpoint não encontrado.");
    }

    private void escrever(HttpServletResponse response, int status, Object corpo) throws IOException {
        response.setStatus(status);

        if (corpo == null) {
            return; // 204: sem conteúdo
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(Json.GSON.toJson(corpo));
    }
}
