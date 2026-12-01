# Leque de Vagas API

API REST em Java 21 e Spring Boot 4.1.1 para gerenciar vagas de emprego em tecnologia voltadas a pessoas iniciantes (estágio e júnior), conectada a um banco PostgreSQL no Supabase.

## A equipe

| Frente | Responsável | Módulo | Rotas principais |
| :--- | :--- | :--- | :--- |
| **Frente 1** | Luciana Neves | Vagas | `GET /vagas`, `GET /vagas/{id}`, `POST /vagas`, `PUT /vagas/{id}`, `DELETE /vagas/{id}` |
| **Frente 2** | Gabriel Mendonça | Empresas | `GET /empresas`, `GET /empresas/{idOuSlug}`, `GET /empresas/{slug}/vagas`, `POST /empresas`, `PUT /empresas/{idOuSlug}`, `DELETE /empresas/{idOuSlug}` |
| **Frente 3** | Gabriel Lobão | Pessoas e Candidaturas | `GET /pessoas`, `GET /pessoas/{id}`, `POST /pessoas`, `PUT /pessoas/{id}`, `DELETE /pessoas/{id}`, `GET /pessoas/{pessoaId}/candidaturas`, `POST /pessoas/{pessoaId}/candidaturas`, `POST /pessoas/{pessoaId}/candidaturas/lote`, `DELETE /pessoas/{pessoaId}/candidaturas/{candidaturaId}` |
| **Frente 4** | Ynara Stanislavovna | Busca e Estatísticas | `GET /vagas/busca`, `GET /estatisticas` |

## Como rodar

### Pré-requisitos
- **JDK 21** instalado e configurado no `PATH` / `JAVA_HOME` (o projeto usa `java.version=21` no `pom.xml`).
- **Maven** é opcional: o repositório já inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`).
- Um projeto no **Supabase** (banco PostgreSQL vazio).

### 1. Configurar o banco no Supabase
1. Crie um projeto novo no [Supabase](https://supabase.com/).
2. No painel do projeto, clique em **Connect → Session pooler** e copie os dados de conexão (host, porta `5432`, usuário `postgres.<id-do-projeto>` e senha).

### 2. Criar o arquivo `.env`
Na raiz da pasta `demo/`, copie o arquivo de exemplo e preencha com as credenciais do seu banco:

```bash
cp .env.example .env
```

Conteúdo esperado no `.env`:

```properties
DB_URL=jdbc:postgresql://aws-0-sa-east-1.pooler.supabase.com:5432/postgres
DB_USER=postgres.SEU-PROJETO
DB_PASSWORD=sua-senha-gerada
```

> O `.env` está no `.gitignore` e nunca deve ser commitado.

### 3. Subir a aplicação

No Linux/macOS:
```bash
./mvnw spring-boot:run
```

No Windows (PowerShell ou Prompt de Comando):
```powershell
.\mvnw.cmd spring-boot:run
```

Na primeira subida num banco vazio, o Hibernate cria as tabelas (`ddl-auto=update`) e o Spring carrega os dados iniciais de `src/main/resources/dados/` (`empresas.sql`, `vagas.sql`, `tecnologias.sql`, `pessoas.sql` e `candidaturas.sql`) automaticamente. A API sobe em `http://localhost:8080`.

### 4. Testar as rotas
Abra o arquivo [`requisicoes.http`](requisicoes.http) (no IntelliJ IDEA ou com a extensão *REST Client* no VS Code) e execute os pedidos de cima para baixo. Cada título traz o status HTTP esperado.

## Mudanças de contrato

- **`GET /vagas` paginado**: deixou de devolver uma lista direta (`[...]`) e passou a devolver um objeto de página (`PaginaDTO`) com os campos `conteudo`, `pagina`, `tamanho`, `totalDeElementos` e `totalDePaginas`.
  - Aceita `?page=0&size=10&sort=campo,asc|desc`.
  - O tamanho da página tem teto de **20** itens (valores maiores são limitados automaticamente).
  - Ordenar por um campo que não existe responde **400 Bad Request**.
- **Empresas por `slug` ou `id`**: as rotas `/empresas/{idOuSlug}` aceitam tanto o slug (ex.: `/empresas/aurora-tech`) quanto o id numérico, e `GET /empresas?nome=...` filtra por parte do nome sem diferenciar maiúsculas e minúsculas.
- **Candidaturas sob pessoa**: as rotas ficam em `/pessoas/{pessoaId}/candidaturas`, incluindo o envio em lote em `POST /pessoas/{pessoaId}/candidaturas/lote` (até 10 vagas por vez).
- **Erros em Problem Details (RFC 9457)**: todas as respostas de erro (`400`, `404`, `409`, `415`, etc.) seguem o padrão `ProblemDetail` (`title`, `status`, `detail`, `instance` e, em erros de validação, `erros`).

## Decisões da equipe

- **Três camadas e DTOs em `record`**: cada frente separa `Controller`, `Service` e `Repository`, usando injeção pelo construtor. Nenhuma entidade JPA entra ou sai diretamente da API — toda entrada e saída passa por DTOs imutáveis (`record`) com validação Bean Validation.
- **Tratamento centralizado de erros**: `GlobalExceptionHandler` estende `ResponseEntityExceptionHandler` para garantir que tanto as exceções de negócio quanto os erros do próprio Spring saiam no formato Problem Details, sem vazar erro `500` para pedidos inválidos ou conflitos (`409`).
- **Desempenho de consultas sem N+1**:
  - Na listagem paginada de vagas, usamos `@EntityGraph(attributePaths = {"empresa"})` com `@BatchSize(size = 20)` nas tecnologias, evitando tanto o problema N+1 quanto a paginação em memória pelo Hibernate.
  - Em `/empresas/{slug}/vagas`, a consulta é feita em 2 selects (empresa + vagas com `empresa` e `tecnologias` no join).
  - Em `/vagas/busca`, todos os filtros opcionais vão no `where` de um único select JPQL com `cast(:param as String)` para compatibilidade com parâmetros `null` no PostgreSQL.
  - Em `/estatisticas`, todas as contagens e agrupamentos (`count`, `group by`) são executados direto no banco.
- **Dirty checking no `PUT`**: as operações de atualização alteram a entidade gerenciada dentro de uma transação (`@Transactional`) sem chamar `save()`, deixando o Hibernate emitir o `UPDATE` no commit.
- **Consistência transacional**: o envio de candidaturas em lote valida todas as vagas antes de gravar dentro de `@Transactional` (tudo ou nada). Ao apagar uma pessoa (`DELETE /pessoas/{id}`), suas candidaturas são removidas juntas na mesma transação; ao tentar apagar uma empresa que ainda tem vagas, a API bloqueia com `409 Conflict`.
- **Carga inicial idempotente**: os scripts SQL em `src/main/resources/dados/` rodam na ordem de dependência (`empresas → vagas → tecnologias → pessoas → candidaturas`) usando `ON CONFLICT DO NOTHING` e `WHERE NOT EXISTS`, permitindo reiniciar a aplicação sem duplicar dados.
