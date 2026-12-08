<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Laboratórios - LabReserva</title>
    <%@ include file="/WEB-INF/jsp/fragmentos/estilo.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/fragmentos/menu.jspf" %>

    <h1>Laboratórios</h1>

    <table>
        <thead>
            <tr>
                <th>Código</th><th>Nome</th><th>Capacidade</th><th>Recursos</th>
                <th>Situação</th><th>Ações</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="lab" items="${laboratorios}">
                <tr>
                    <td><c:out value="${lab.codigo}"/></td>
                    <td><c:out value="${lab.nome}"/></td>
                    <td>${lab.capacidade}</td>
                    <td><c:out value="${lab.recursos}"/></td>
                    <td>${lab.ativo ? 'Ativo' : 'Inativo'}</td>
                    <td>
                        <a href="?editar=${lab.id}">Editar</a>
                        <form class="linha" method="post"
                              action="${pageContext.request.contextPath}/admin/laboratorios">
                            <input type="hidden" name="id" value="${lab.id}">
                            <button type="submit" name="acao" value="${lab.ativo ? 'desativar' : 'ativar'}">
                                ${lab.ativo ? 'Desativar' : 'Ativar'}
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <c:set var="idForm" value="${not empty idEdicao ? idEdicao : formulario.id}"/>

    <h2>${empty idForm ? 'Novo laboratório' : 'Editar laboratório'}</h2>

    <form method="post" action="${pageContext.request.contextPath}/admin/laboratorios">
        <input type="hidden" name="acao" value="salvar">
        <input type="hidden" name="id" value="<c:out value='${idForm}'/>">

        <p><label for="codigo">Código:</label>
           <input type="text" id="codigo" name="codigo" maxlength="20"
                  value="<c:out value='${formulario.codigo}'/>" required></p>

        <p><label for="nome">Nome:</label>
           <input type="text" id="nome" name="nome" maxlength="120"
                  value="<c:out value='${formulario.nome}'/>" required></p>

        <p><label for="capacidade">Capacidade:</label>
           <input type="number" id="capacidade" name="capacidade" min="1"
                  value="${formulario.capacidade > 0 ? formulario.capacidade : ''}" required></p>

        <p><label for="recursos">Recursos:</label>
           <input type="text" id="recursos" name="recursos"
                  value="<c:out value='${formulario.recursos}'/>"></p>

        <p><label for="ativo">Ativo:</label>
           <input type="checkbox" id="ativo" name="ativo"
                  ${empty formulario or formulario.ativo ? 'checked' : ''}></p>

        <button type="submit">Salvar</button>
        <c:if test="${not empty idForm}">
            <a href="${pageContext.request.contextPath}/admin/laboratorios">Cancelar edição</a>
        </c:if>
    </form>
</main>
</body>
</html>
