<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Login - LabReserva</title>
</head>
<body>

    <h1>LabReserva</h1>
    <h2>Entrar</h2>

    <p style="color:red"><c:out value="${erro}"/></p>

    <form method="post"
          action="${pageContext.request.contextPath}/login">

        <label for="email">E-mail:</label>
        <input
            type="email"
            id="email"
            name="email"
            value="<c:out value='${cookie.emailLembrado.value}'/>"
            required
        >

        <br><br>

        <label for="senha">Senha:</label>
        <input
            type="password"
            id="senha"
            name="senha"
            required
        >

        <br><br>

        <label>
            <input
                type="checkbox"
                name="lembrarEmail"
                value="on"
                ${not empty cookie.emailLembrado ? 'checked' : ''}
            >
            Lembrar meu e-mail
        </label>

        <br><br>

        <button type="submit">Entrar</button>
    </form>

</body>
</html>
