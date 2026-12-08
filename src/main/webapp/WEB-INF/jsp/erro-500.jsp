<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" session="false" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Erro 500 - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<main>
    <h1>Erro 500</h1>
    <p>Algo deu errado do nosso lado. Tente novamente em instantes.</p>
    <p><a href="${pageContext.request.contextPath}/agenda">Voltar para a agenda</a></p>
</main>
</body>
</html>
