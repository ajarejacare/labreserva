<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Nova reserva</title>
</head>
<body>

    <h1>Solicitar reserva</h1>

    <c:if test="${not empty erro}">
        <p style="color:red">${erro}</p>
    </c:if>

    <c:if test="${not empty erros}">
        <ul style="color:red">
            <c:forEach var="erroItem" items="${erros}">
                <li>${erroItem}</li>
            </c:forEach>
        </ul>
    </c:if>

    <form method="post"
          action="${pageContext.request.contextPath}/reservas/nova">

        <label for="laboratorioId">Laboratório:</label>
        <select name="laboratorioId" id="laboratorioId" required>
            <c:forEach var="lab" items="${laboratorios}">
                <option value="${lab.id}"
                    ${lab.id == reserva.laboratorioId ? 'selected' : ''}>
                    ${lab.codigo} - ${lab.nome} (cap. ${lab.capacidade})
                </option>
            </c:forEach>
        </select>

        <br><br>

        <label for="data">Data:</label>
        <input type="date" id="data" name="data" value="${reserva.data}" required>

        <br><br>

        <label for="horaInicio">Horário de início:</label>
        <input type="time" id="horaInicio" name="horaInicio"
               value="${reserva.horaInicio}" step="3600" required>

        <br><br>

        <label for="horaFim">Horário de término:</label>
        <input type="time" id="horaFim" name="horaFim"
               value="${reserva.horaFim}" step="3600" required>

        <br><br>

        <label for="participantes">Participantes:</label>
        <input type="number" id="participantes" name="participantes"
               value="${reserva.participantes > 0 ? reserva.participantes : ''}"
               min="1" required>

        <br><br>

        <label for="finalidade">Finalidade:</label>
        <textarea id="finalidade" name="finalidade" minlength="5"
                  maxlength="200" required><c:out value="${reserva.finalidade}"/></textarea>

        <br><br>

        <c:if test="${sessionScope.usuario.perfil == 'PROFESSOR' or sessionScope.usuario.perfil == 'ADMIN'}">
            <label for="semanas">Repetir por semanas:</label>
            <select name="semanas" id="semanas">
                <option value="1" ${empty param.semanas or param.semanas == '1' ? 'selected' : ''}>Não repetir</option>
                <c:forEach var="s" begin="2" end="8">
                    <option value="${s}" ${param.semanas == s ? 'selected' : ''}>${s} semanas</option>
                </c:forEach>
            </select>
            <br><br>
        </c:if>

        <button type="submit">Enviar reserva</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/agenda">
        Voltar à agenda
    </a></p>

</body>
</html>