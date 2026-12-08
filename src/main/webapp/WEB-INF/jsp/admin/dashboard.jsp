<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Dashboard - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/fragmentos/menu.jspf" %>

    <h1>Dashboard</h1>
    <p>Semana de ${dashboard.inicioSemana} a ${dashboard.fimSemana}.
       Usuários on-line agora: <strong>${dashboard.usuariosOnline}</strong></p>

    <h2>Ocupação da semana por laboratório</h2>
    <table>
        <thead><tr><th>Laboratório</th><th>Ocupação</th></tr></thead>
        <tbody>
            <c:forEach var="o" items="${dashboard.ocupacaoSemanal}">
                <tr>
                    <td><c:out value="${o.codigo} - ${o.nome}"/></td>
                    <td>
                        <span class="barra"><span style="width:${o.percentual}%"></span></span>
                        ${o.percentual}%
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <h2>Reservas por status</h2>
    <table>
        <thead><tr><th>Status</th><th>Total</th></tr></thead>
        <tbody>
            <c:forEach var="item" items="${dashboard.reservasPorStatus}">
                <tr><td><c:out value="${item.key}"/></td><td>${item.value}</td></tr>
            </c:forEach>
        </tbody>
    </table>

    <h2>Laboratórios mais usados</h2>
    <c:if test="${empty dashboard.laboratoriosMaisUsados}"><p>Sem dados ainda.</p></c:if>
    <ol>
        <c:forEach var="u" items="${dashboard.laboratoriosMaisUsados}">
            <li><c:out value="${u.codigo} - ${u.nome}"/>: ${u.reservasConfirmadas} reservas confirmadas</li>
        </c:forEach>
    </ol>

    <h2>Horário de maior procura</h2>
    <c:choose>
        <c:when test="${empty dashboard.horarioMaiorProcura}"><p>Sem dados ainda.</p></c:when>
        <c:otherwise>
            <p><strong>${dashboard.horarioMaiorProcura.hora}</strong>
               (${dashboard.horarioMaiorProcura.totalReservas} reservas começam nesse horário)</p>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
