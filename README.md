# API Frente de Loja

API REST em **Java 21 + Spring Boot 3** para o back-end de um e-commerce ("Frente de Loja"), construída como projeto de aprendizado prático. Primeiro módulo: **cadastro de clientes** sobre a tabela legada `public.crcli` (PostgreSQL).

> Projeto de estudo. Documentação detalhada, passo a passo para replicar novos módulos: [`docs/PASSO_A_PASSO.md`](docs/PASSO_A_PASSO.md).

## Stack

| Área | Tecnologia |
|---|---|
| Linguagem / build | Java 21 (records), Maven |
| Framework | Spring Boot 3.5 (Web, Validation, Actuator) |
| Persistência | Spring Data JPA + Hibernate, PostgreSQL |
| Segurança | Spring Security (HTTP Basic, perfis USER/ADMIN, stateless) |
| Documentação da API | springdoc-openapi (Swagger UI), API versionada em `/api/v1` |
| Mensageria | Apache Kafka (eventos de cliente, opcional) |
| Logs | SLF4J/Logback com `requestId` (MDC) |
| Testes | JUnit 5 + Mockito |
| Infra local | Docker Compose (Postgres e Kafka) |

## Arquitetura

Pacotes **por funcionalidade** (`cliente`, futuramente `pedido`, `item`...) e, dentro de cada um, camadas:

```
controller  ->  service  ->  repository  ->  banco
   (HTTP)      (regras,       (Spring Data)
                transação)
dto (records de entrada/saída)  |  entity (mapeamento JPA)  |  mapper  |  event
```

Por que assim e não MVC puro? MVC organiza por camada técnica e mistura entidade e resposta da API; aqui a entidade (banco legado) fica isolada atrás de DTOs, e cada módulo é autocontido, o que facilita copiar a pasta `cliente` para criar `pedido`. É mais simples que Hexagonal/Clean completa, com a mesma separação de responsabilidades que importa neste estágio.

## Regras importantes sobre a base legada

- A estrutura da tabela **não é alterada**: `ddl-auto: none` e **sem Flyway/Liquibase**.
- Só a PK e as colunas `NOT NULL` são mapeadas. INSERT/UPDATE só tocam essas colunas; as demais ficam intactas (NULL/DEFAULT do banco).
- `DELETE` físico vem **desabilitado** (`app.clientes.permitir-exclusao-fisica=false`). Só habilite em ambiente de testes.

## Executando

### Pré-requisitos
JDK 21, IntelliJ IDEA (plugin Lombok incluso nas versões atuais; ative *Settings > Build > Compiler > Annotation Processors > Enable*), Docker (opcional, para banco local).

### Opção A: banco local (recomendado para estudar)
```bash
docker compose up -d          # Postgres em localhost:5433 com 120 clientes de exemplo
```
No IntelliJ, execute a configuração **ApiFrenteLoja (dev)** (pasta `.run`) ou `mvn spring-boot:run -Dspring-boot.run.profiles=dev`.

### Opção B: banco real (PostgreSQL remoto)
Configure variáveis de ambiente (IntelliJ: *Run > Edit Configurations > Environment variables*). Veja `.env.example`:

```
DB_URL=jdbc:postgresql://HOST:5432/NOME_DO_BANCO
DB_USER=...
DB_PASSWORD=...
APP_USER_PASSWORD=...
APP_ADMIN_PASSWORD=...
```
**Nunca commite senhas.** O `.gitignore` já ignora `.env`.

### Kafka (opcional)
```bash
docker compose --profile kafka up -d
# e rode a aplicação com KAFKA_ENABLED=true
```
Eventos `CRIADO`/`ATUALIZADO`/`EXCLUIDO` vão para o tópico `frenteloja.clientes.v1` após o commit.

## Endpoints (`/api/v1/clientes`)

| Método | Caminho | Descrição | Perfil |
|---|---|---|---|
| GET | `/api/v1/clientes?page=0&size=50&sort=codCliente` | Lista paginada (50 por página, máx. 100) | USER, ADMIN |
| GET | `/api/v1/clientes/{codigo}` | Procura por código | USER, ADMIN |
| POST | `/api/v1/clientes` | Inclui (201 + `Location`) | USER, ADMIN |
| PUT | `/api/v1/clientes/{codigo}` | Atualiza | USER, ADMIN |
| DELETE | `/api/v1/clientes/{codigo}` | Exclui (se habilitado) | ADMIN |

- Swagger UI: http://localhost:8080/swagger-ui.html (botão **Authorize**, Basic)
- Health: http://localhost:8080/actuator/health
- Exemplos prontos para o IntelliJ: [`requests/clientes.http`](requests/clientes.http) e [`requests/itens-pedido-venda.http`](requests/itens-pedido-venda.http)

Perfil `dev`: `usuario/user123` (USER) e `admin/admin123` (ADMIN).

### Formato de erro (RFC 9457)
```json
{ "title": "Dados inválidos", "status": 400, "detail": "Um ou mais campos são inválidos.",
  "campos": { "pesJur": "deve ser F (física) ou J (jurídica)" } }
```
Códigos: 400 validação, 401/403 segurança, 404 não encontrado, 409 conflito/integridade (código duplicado, cidade inexistente, FK), 500 inesperado.

## Testes
```bash
mvn test
```

## Estrutura
```
src/main/java/br/com/frenteloja/api
├── config/            SecurityConfig, OpenApiConfig, RequestLoggingFilter
├── shared/            exceções, GlobalExceptionHandler, PaginaResponse
└── cliente/           controller, service, repository, entity, dto, mapper, event, config
docker/init-dev.sql    schema reduzido para o banco local
docs/PASSO_A_PASSO.md  guia didático
```

## Roadmap
- [x] Clientes
- [x] Pedidos e itens do pedido
- [ ] Produtos
- [ ] JWT/OAuth2, Testcontainers, Dockerfile e CI (GitHub Actions)
