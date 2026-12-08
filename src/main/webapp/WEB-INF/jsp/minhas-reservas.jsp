<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Minhas reservas - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/fragmentos/menu.jspf" %>

    <h1>Minhas reservas</h1>

    <c:if test="${empty reservas}">
        <p>Você ainda não tem reservas.</p>
    </c:if>

    <c:if test="${not empty reservas}">
        <table>
            <thead>
                <tr>
                    <th>Laboratório</th><th>Data</th><th>Início</th><th>Fim</th>
                    <th>Participantes</th><th>Finalidade</th><th>Status</th><th></th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${reservas}">
                    <tr>
                        <td><c:out value="${r.laboratorioCodigo}"/></td>
                        <td>${r.data}</td>
                        <td>${r.horaInicio}</td>
                        <td>${r.horaFim}</td>
                        <td>${r.participantes}</td>
                        <td><c:out value="${r.finalidade}"/></td>
                        <td class="${r.status}"><c:out value="${r.status}"/></td>
                        <td>
                            <c:if test="${r.podeCancelar}">
                                <form class="linha" method="post"
                                      action="${pageContext.request.contextPath}/minhas-reservas">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <button type="submit">Cancelar</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:if>
</main>
</body>
</html>
