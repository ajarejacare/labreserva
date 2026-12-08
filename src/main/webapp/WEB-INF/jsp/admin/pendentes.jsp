<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Pendentes - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/fragmentos/menu.jspf" %>

    <h1>Reservas pendentes</h1>

    <c:if test="${empty reservas}">
        <p>Nenhuma reserva aguardando aprovação.</p>
    </c:if>

    <c:if test="${not empty reservas}">
        <table>
            <thead>
                <tr>
                    <th>Solicitante</th><th>Laboratório</th><th>Data</th><th>Início</th>
                    <th>Fim</th><th>Participantes</th><th>Finalidade</th><th>Ação</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${reservas}">
                    <tr>
                        <td><c:out value="${r.usuarioNome}"/></td>
                        <td><c:out value="${r.laboratorioCodigo}"/></td>
                        <td>${r.data}</td>
                        <td>${r.horaInicio}</td>
                        <td>${r.horaFim}</td>
                        <td>${r.participantes}</td>
                        <td><c:out value="${r.finalidade}"/></td>
                        <td>
                            <form class="linha" method="post"
                                  action="${pageContext.request.contextPath}/admin/pendentes">
                                <input type="hidden" name="id" value="${r.id}">
                                <button type="submit" name="acao" value="aprovar">Aprovar</button>
                                <button type="submit" name="acao" value="recusar">Recusar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:if>
</main>
</body>
</html>
