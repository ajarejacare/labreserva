# Sobre o projeto

O **LabReserva** é um sistema web para reservar laboratórios do campus. Ele substitui planilhas e mensagens por uma agenda única, com regras claras de quem pode reservar o quê.

| Perfil | O que pode fazer |
|---|---|
| **Aluno** | Consultar agendas, pedir reservas (nascem **PENDENTES** e precisam de aprovação) e cancelar as suas. Até 2 h por reserva e no máximo 2 reservas futuras ativas. |
| **Professor** | Tudo do aluno, mas a reserva já nasce **CONFIRMADA**, com até 4 h, e pode criar **reservas recorrentes** (2 a 8 semanas, tudo ou nada). |
| **Administrador** | Tudo, mais aprovar/recusar pendentes, cadastrar e ativar laboratórios, ver o dashboard e cancelar qualquer reserva. |

Além das páginas, há uma **API REST** (`/api/*`) com as mesmas operações e uma **API pública** (`/api/publico/agenda`) que mostra a agenda sem login e sem revelar quem reservou. Um **importador de linha de comando** carrega reservas do semestre a partir de um CSV.

## Tecnologias

| Item | Versão |
|---|---|
| Banco de dados | **MySQL 8.x** |
| Java | 17 ou superior (testado com 21) |
| Servidor | Apache Tomcat **11** (Jakarta Servlet 6.1) |
| Driver JDBC | MySQL Connector/J 9.1.0 |
| JSTL | Jakarta JSTL 3.0 (`jakarta.servlet.jsp.jstl-api` 3.0.0 + `org.glassfish.web:jakarta.servlet.jsp.jstl` 3.0.1) |
| Gson | 2.11.0 |
| Build | Maven 3.9+ |

