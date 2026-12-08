package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;
import java.util.List;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Página /admin/laboratorios (só ADMIN): cadastro, edição e ativação.
 *
 * GET              -> lista + formulário de cadastro
 * GET ?editar=ID   -> lista + formulário preenchido para edição
 * POST acao=salvar -> cria (sem id) ou edita (com id)
 * POST acao=ativar/desativar -> liga ou desliga o laboratório
 */
@WebServlet("/admin/laboratorios")
public class LaboratoriosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();
    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        PaginaUtil.exibirAviso(request);

        String editar = request.getParameter("editar");
        if (editar != null) {
            try {
                request.setAttribute("formulario", laboratorioService.buscarPorId(
                        PaginaUtil.usuario(request), Long.parseLong(editar)));
            } catch (NumberFormatException | AplicacaoException e) {
                request.setAttribute("erro", "Laboratório não encontrado para edição.");
            }
        }

        mostrar(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSessao admin = PaginaUtil.usuario(request);
        String acao = request.getParameter("acao");

        try {
            if ("ativar".equals(acao) || "desativar".equals(acao)) {
                laboratorioService.alterarAtivo(admin, Long.parseLong(request.getParameter("id")),
                        "ativar".equals(acao));
                PaginaUtil.avisar(request, "Laboratório " + ("ativar".equals(acao) ? "ativado." : "desativado."));
                response.sendRedirect(PaginaUtil.caminho(request, "/admin/laboratorios"));
                return;
            }

            Laboratorio lab = lerFormulario(request);

            List<String> erros = validator.validar(lab);
            if (!erros.isEmpty()) {
                request.setAttribute("erros", erros);
                request.setAttribute("formulario", lab);
                request.setAttribute("idEdicao", request.getParameter("id"));
                mostrar(request, response);
                return;
            }

            String id = request.getParameter("id");
            if (id == null || id.isBlank()) {
                laboratorioService.cadastrar(admin, lab);
                PaginaUtil.avisar(request, "Laboratório cadastrado.");
            } else {
                laboratorioService.atualizar(admin, Long.parseLong(id.trim()), lab);
                PaginaUtil.avisar(request, "Laboratório atualizado.");
            }

            response.sendRedirect(PaginaUtil.caminho(request, "/admin/laboratorios"));

        } catch (NumberFormatException e) {
            request.setAttribute("erro", "Dados inválidos. Confira os campos numéricos.");
            mostrar(request, response);

        } catch (AplicacaoException e) {
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("formulario", lerFormularioSeguro(request));
            request.setAttribute("idEdicao", request.getParameter("id"));
            mostrar(request, response);
        }
    }

    private Laboratorio lerFormulario(HttpServletRequest request) {
        Laboratorio lab = new Laboratorio();
        lab.setCodigo(request.getParameter("codigo"));
        lab.setNome(request.getParameter("nome"));
        lab.setRecursos(request.getParameter("recursos"));
        lab.setAtivo("on".equals(request.getParameter("ativo")));

        String capacidade = request.getParameter("capacidade");
        lab.setCapacidade(capacidade == null || capacidade.isBlank()
                ? 0 : Integer.parseInt(capacidade.trim()));
        return lab;
    }

    private Laboratorio lerFormularioSeguro(HttpServletRequest request) {
        try {
            return lerFormulario(request);
        } catch (NumberFormatException e) {
            return new Laboratorio();
        }
    }

    private void mostrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("laboratorios",
                laboratorioService.listar(PaginaUtil.usuario(request)));
        request.getRequestDispatcher("/WEB-INF/jsp/admin/laboratorios.jsp").forward(request, response);
    }
}
