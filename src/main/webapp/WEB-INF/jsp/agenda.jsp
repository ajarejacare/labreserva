<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Agenda - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/fragmentos/menu.jspf" %>

    <h1>Agenda da semana</h1>

    <c:if test="${empty laboratorios}">
        <p>Nenhum laboratório ativo cadastrado.</p>
    </c:if>

    <c:if test="${not empty laboratorios}">
        <form method="get" action="${pageContext.request.contextPath}/agenda">
            <label for="lab">Laboratório:</label>
            <select name="lab" id="lab" onchange="this.form.submit()">
                <c:forEach var="lab" items="${laboratorios}">
                    <option value="${lab.id}" ${lab.id == laboratorioSelecionado ? 'selected' : ''}>
                        <c:out value="${lab.codigo} - ${lab.nome}"/>
                    </option>
                </c:forEach>
            </select>
            <input type="hidden" name="semana" value="${semanaAtual}">
            <noscript><button type="submit">Ver</button></noscript>
        </form>

        <p>
            <a href="?lab=${laboratorioSelecionado}&amp;semana=${semanaAnterior}">&laquo; Semana anterior</a>
            | Semana de <strong>${semanaAtual}</strong> |
            <a href="?lab=${laboratorioSelecionado}&amp;semana=${proximaSemana}">Próxima semana &raquo;</a>
        </p>

        <table>
            <thead>
                <tr>
                    <th>Hora</th>
                    <c:forEach var="dia" items="${grade.dias}">
                        <th><c:out value="${dia.rotulo}"/></th>
                    </c:forEach>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="linha" items="${grade.linhas}">
                    <tr>
                        <th><c:out value="${linha.hora}"/></th>
                        <c:forEach var="celula" items="${linha.celulas}">
                            <td class="${celula.situacao}">
                                <c:choose>
                                    <c:when test="${celula.situacao == 'LIVRE'}">
                                        <a href="${celula.linkReservar}">livre</a>
                                    </c:when>
                                    <c:when test="${celula.situacao == 'PASSADO'}">-</c:when>
                                    <c:otherwise><c:out value="${celula.situacao}"/></c:otherwise>
                                </c:choose>
                            </td>
                        </c:forEach>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:if>
</main>
</body>
</html>
