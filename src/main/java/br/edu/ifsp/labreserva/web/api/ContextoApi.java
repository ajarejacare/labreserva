package br.edu.ifsp.labreserva.web.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

import com.google.gson.JsonParseException;

import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Tudo o que um Command pode precisar da requisição, sem expor o HttpServletResponse:
 * usuário logado, variáveis do caminho ({id}), parâmetros e o corpo JSON.
 */
public class ContextoApi {

    private final HttpServletRequest requisicao;
    private final Map<String, String> variaveisDoCaminho;

    public ContextoApi(HttpServletRequest requisicao, Map<String, String> variaveisDoCaminho) {
        this.requisicao = requisicao;
        this.variaveisDoCaminho = variaveisDoCaminho;
    }

    /** Usuário da sessão, ou null (rotas públicas e login). Nunca cria sessão. */
    public UsuarioSessao usuario() {
        HttpSession sessao = requisicao.getSession(false);
        return sessao == null ? null : (UsuarioSessao) sessao.getAttribute("usuario");
    }

    /** Acesso à requisição, necessário só para login/logout (criar e invalidar sessão). */
    public HttpServletRequest requisicao() {
        return requisicao;
    }

    /** Número do caminho, ex.: o {id} de /api/reservas/{id}. */
    public long idDoCaminho() {
        return Long.parseLong(variaveisDoCaminho.get("id"));
    }

    public String parametro(String nome) {
        return requisicao.getParameter(nome);
    }

    /** Data em AAAA-MM-DD num parâmetro; null se não veio; 400 se estiver mal escrita. */
    public LocalDate parametroData(String nome) {
        String valor = requisicao.getParameter(nome);

        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (Exception e) {
            throw new DadosInvalidosException("O parâmetro '" + nome + "' deve estar no formato AAAA-MM-DD.");
        }
    }

    /** Lê o corpo JSON como o DTO de entrada. Corpo ausente ou JSON ruim viram 400. */
    public <T> T corpo(Class<T> tipo) {
        try (BufferedReader leitor = requisicao.getReader()) {
            T dto = Json.GSON.fromJson(leitor, tipo);

            if (dto == null) {
                throw new DadosInvalidosException("Corpo da requisição ausente.");
            }
            return dto;

        } catch (JsonParseException e) {
            throw new DadosInvalidosException(
                    "JSON inválido ou com campo no formato errado (datas: AAAA-MM-DD, horas: HH:mm).");
        } catch (IOException e) {
            throw new DadosInvalidosException("Não foi possível ler o corpo da requisição.");
        }
    }
}
