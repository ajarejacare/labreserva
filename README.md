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

## Como executar

### 1. Banco de dados
```bash
mysql -u root -p < schema.sql
```
O script cria o banco `labreserva`, as tabelas e os dados de teste (4 laboratórios, sendo um inativo, e reservas passadas e futuras em todos os status).

### 2. Conexão (`context.xml`)
Em `src/main/webapp/META-INF/context.xml` troque `TROQUE_PELA_SUA_SENHA` pela senha do seu MySQL (e `username`/`url`, se for preciso). **Não faça commit da senha real.**

Copie o driver `mysql-connector-j-9.1.0.jar` para a pasta `lib/` do Tomcat: o pool de conexões é criado pelo servidor, não pela aplicação.

### 3. Deploy no Tomcat 11
```bash
mvn clean package
cp target/labreserva.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh        # no Windows: startup.bat
```
Abra <http://localhost:8080/labreserva/>.

### 4. Importador de linha de comando
Roda **fora** do Tomcat. Com o MySQL no ar:
```bash
mvn -q compile exec:java \
  -Dexec.mainClass=br.edu.ifsp.labreserva.cli.ImportadorReservas \
  -Dexec.classpathScope=compile \
  -Dexec.args="--csv exemplos/reservas-semestre.csv --email admin@ifsp.edu.br --senha admin123 --db-url jdbc:mysql://localhost:3306/labreserva --db-usuario root --db-senha SUA_SENHA"
```
As opções do banco e do administrador também aceitam variáveis de ambiente: `LABRESERVA_DB_URL`, `LABRESERVA_DB_USUARIO`, `LABRESERVA_DB_SENHA`, `LABRESERVA_ADMIN_EMAIL`, `LABRESERVA_ADMIN_SENHA`.

O CSV tem cabeçalho e as colunas `email;laboratorio;data;inicio;fim;participantes;finalidade;semanas` (`semanas` é opcional; de 2 a 8 cria reserva recorrente). O programa mostra `OK` ou o motivo do erro de cada linha e **continua** nas seguintes. Veja `exemplos/reservas-semestre.csv` (ajuste as datas para dias úteis dentro dos próximos 30 dias).

### Usuários de teste
Senhas de teste, criadas pelo `schema.sql` (não são senhas reais):

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | `admin@ifsp.edu.br` | `admin123` |
| Professor | `professor@ifsp.edu.br` | `prof123` |
| Aluno | `aluno@ifsp.edu.br` | `aluno123` |

(Há também `professora@`, `aluno2@` e `aluna3@ifsp.edu.br`, com as mesmas senhas do perfil.)

## Arquitetura

### Camadas
```
Página (JSP) ──► Page Controller ─┐
                                  ├─► Service ──► DAO ──► MySQL (pool JNDI)
API REST ──► FrontController ─►Command ─┤
Linha de comando (ImportadorReservas) ──┘
```
- **model / dao**: entidades e acesso ao banco com `PreparedStatement`.
- **service**: contratos (`ReservaService`...) e implementações (`ReservaServiceImpl`...). **Todas as regras de negócio e de perfil estão aqui.** Nenhuma classe de service usa a API de Servlets, e o usuário autenticado entra como parâmetro. Por isso a web, a API e o importador usam exatamente as mesmas operações.
- **web.page**: um Page Controller por página. Só traduz formulário → objeto e resposta → JSP.
- **web.api**: `FrontController` (único servlet de `/api/*`) com uma tabela de rotas. Cada endpoint é um `Command`; criar um endpoint novo é só registrar mais um `Command` na tabela.
- **dto**: toda entrada e saída JSON passa por DTOs. A conversão entre entidade e DTO acontece em um ponto só (`Montador`, e nos serviços ao montar listas). Nenhum DTO de usuário tem senha.
- **validator**: devolvem a lista de **todos** os erros de uma vez.

### Onde ficam as transações (J05, J06, J07)
Nos serviços, via `util.Transacao`, que abre a conexão, desliga o autocommit, dá `commit` no sucesso ou `rollback` em qualquer exceção, restaura o autocommit e devolve a conexão ao pool (N03). O DAO nunca controla transação: recebe a `Connection` pronta.
- **Criar reserva**: o laboratório é travado (`SELECT ... FOR UPDATE`), o conflito é verificado e a reserva é inserida na mesma transação. Duas requisições simultâneas para a mesma faixa não geram duas reservas.
- **Reserva recorrente**: todas as semanas são verificadas antes de gravar; se qualquer uma falhar, nada é gravado e o erro lista as datas.
- **Aprovar**: trava a reserva e o laboratório, confere o conflito de novo e muda o status na mesma transação.

### Ordem dos filtros (`web.xml`) e justificativa
1. **FiltroEncoding**: primeiro de todos, para que qualquer leitura de parâmetro ou escrita de resposta feita pelos filtros seguintes já use UTF-8. Depois que um parâmetro é lido, não dá mais para trocar a codificação.
2. **FiltroAuditoria**: envolve o resto da cadeia, então mede a duração total e registra o status final, inclusive quando a requisição é barrada (302, 401, 403).
3. **FiltroAutenticacao**: barra quem não está logado antes de qualquer regra de perfil. Não cria sessão.
4. **FiltroAutorizacao**: só faz sentido depois de saber quem é o usuário. Responde 403 para quem não é ADMIN nas rotas administrativas.

### Cookie × sessão (S05)
O **usuário logado** vai na **sessão**: é dado sensível para o servidor, que expira em 30 minutos de inatividade e some no logout. Já o **último laboratório consultado** é só uma preferência de conforto: não é sensível, não pode depender de estar logado e deve sobreviver ao logout e ao fim da sessão (por isso o cookie dura 30 dias). Se estivesse na sessão, seria perdido toda vez que o usuário saísse. Pelo mesmo motivo, o "lembrar meu e-mail" também é cookie (só o e-mail, `HttpOnly`, 30 dias).

A sessão guarda um único objeto (`UsuarioSessao`: id, nome e perfil), nunca a senha. A única outra coisa que passa por ela é a mensagem de confirmação do padrão PRG, que é removida na primeira exibição.

### Conexão do importador (N02)
A aplicação web obtém conexões **somente por JNDI** (`java:comp/env/jdbc/LabReservaDB`, pool declarado em `META-INF/context.xml`), sem `DriverManager`. O importador roda fora do Tomcat, onde não existe JNDI. Por isso ele monta o próprio `DataSource` (`cli.FonteDeDadosSimples`, que usa `DriverManager` e fica restrito ao pacote `cli`) com os dados recebidos por argumento ou variável de ambiente, e o entrega a `ConexaoFactory.configurar(...)` antes de chamar os serviços.

### Exceções → HTTP
| Exceção | Status |
|---|---|
| `DadosInvalidosException` | 400 |
| `CredenciaisInvalidasException` | 401 |
| `AcessoNegadoException` | 403 |
| `NaoEncontradoException` | 404 |
| `ConflitoHorarioException` | 409 |
| `RegraNegocioException` | 422 |

Na interface web, as páginas de erro 403, 404 e 500 são próprias. Na API todo erro é `{"erro": "..."}`.

## API e Postman

A pasta `postman/` tem a coleção (`LabReserva.postman_collection.json`) e o ambiente (`LabReserva.postman_environment.json`, com `baseUrl` e os usuários de teste).

### Como rodar
1. No Postman: **Import** → selecione os dois arquivos da pasta `postman/`.
2. Escolha o ambiente **LabReserva** (canto superior direito). Se o Tomcat não estiver em `localhost:8080/labreserva`, altere `baseUrl`.
3. Recrie o banco (`mysql -u root -p < schema.sql`) e suba a aplicação.
4. Clique com o botão direito na coleção → **Run collection** → **Run LabReserva**. As requisições rodam em sequência, de cima para baixo; todas têm testes na aba *Tests*.

A coleção calcula sozinha as datas (dias úteis, no futuro e a menos de 30 dias) e cria um laboratório novo a cada execução, então também pode ser executada mais de uma vez no mesmo banco.

Resultado do Collection Runner: **43 requisições, 76 testes, 0 falhas**.

![Resultado do Collection Runner](docs/prints/collection-runner.png)

### Endpoints
| Método | Endpoint | Acesso | Status |
|---|---|---|---|
| POST | `/api/auth/login` | todos | 200 · 401 |
| POST | `/api/auth/logout` | logado | 204 |
| GET | `/api/auth/me` | logado | 200 · 401 |
| GET | `/api/laboratorios` | logado | 200 |
| POST | `/api/laboratorios` | ADMIN | 201 · 400 · 403 |
| PUT | `/api/laboratorios/{id}` | ADMIN | 200 · 400 · 403 · 404 |
| GET | `/api/reservas` | logado | 200 |
| POST | `/api/reservas` | logado | 201 · 400 · 409 · 422 |
| POST | `/api/reservas/recorrentes` | PROFESSOR/ADMIN | 201 · 400 · 403 · 409 · 422 |
| DELETE | `/api/reservas/{id}` | dono/ADMIN | 204 · 403 · 404 · 422 |
| PATCH | `/api/reservas/{id}/aprovar` | ADMIN | 204 · 403 · 404 · 409 |
| PATCH | `/api/reservas/{id}/recusar` | ADMIN | 204 · 403 · 404 |
| GET | `/api/dashboard` | ADMIN | 200 · 403 |
| GET | `/api/publico/agenda?lab=&data=` | sem login | 200 · 404 |

Datas no formato `AAAA-MM-DD` e horas em `HH:mm`. Todo erro responde `{"erro": "..."}`: **409** para conflito de horário e **422** para regra violada.

## Telas

| Página | Acesso | Print |
|---|---|---|
| `/login` | todos | ![login](docs/prints/login.png) |
| `/agenda` | logado | ![agenda](docs/prints/agenda.png) |
| `/reservas/nova` | logado | ![nova reserva](docs/prints/nova-reserva.png) |
| `/minhas-reservas` | logado | ![minhas reservas](docs/prints/minhas-reservas.png) |
| `/admin/pendentes` | ADMIN | ![pendentes](docs/prints/admin-pendentes.png) |
| `/admin/laboratorios` | ADMIN | ![laboratórios](docs/prints/admin-laboratorios.png) |
| `/admin/dashboard` | ADMIN | ![dashboard](docs/prints/admin-dashboard.png) |

## Autores

| Nome completo | Prontuário | Temas |
|---|---|---|
| Eric Rizzo Cesar | AQ3038203 | J W F S |
| Guilherme Sassaki Kawamoto | AQ303884X | N L D A G TF |
| _Nome do integrante 3_ | _prontuário_ | _temas_ |
