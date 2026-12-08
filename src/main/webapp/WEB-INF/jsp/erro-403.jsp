<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" session="false" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Erro 403 - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<main>
    <h1>Erro 403</h1>
    <p>Você não tem permissão para acessar esta página.</p>
    <p><a href="${pageContext.request.contextPath}/agenda">Voltar para a agenda</a></p>
</main>
</body>
</html>
