# Portfolio Manager

Sistema para gerenciamento do portfólio de projetos, desenvolvido com **Spring Boot 3**, **JPA/Hibernate**, **PostgreSQL**, arquitetura **MVC** e princípios **SOLID**.

## Requisitos

- Java 17+
- Maven 3.9+
- Docker (opcional, para PostgreSQL)

## Como executar

### 1. Subir o banco PostgreSQL

```bash
docker compose up -d
```

### 2. Executar a aplicação

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

### 3. Documentação Swagger

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

### 4. Autenticação

| Campo    | Valor      |
|----------|------------|
| Usuário  | `admin`    |
| Senha    | `admin123` |

Use **HTTP Basic Auth** nos endpoints protegidos (`/api/projects`, `/api/reports`, `/api/members`).

A API externa mockada (`/api/external/members`) é pública para simular integração.

## Fluxo recomendado

1. **Criar membros** na API externa mockada:

```bash
curl -X POST http://localhost:8080/api/external/members \
  -H "Content-Type: application/json" \
  -d "{\"nome\":\"Maria Silva\",\"atribuicao\":\"gerente\"}"

curl -X POST http://localhost:8080/api/external/members \
  -H "Content-Type: application/json" \
  -d "{\"nome\":\"João Santos\",\"atribuicao\":\"funcionario\"}"
```

2. **Criar projeto** (com autenticação):

```bash
curl -X POST http://localhost:8080/api/projects \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Projeto Alpha\",\"startDate\":\"2024-01-01\",\"expectedEndDate\":\"2024-06-01\",\"totalBudget\":150000,\"description\":\"Projeto piloto\",\"managerExternalId\":1}"
```

3. **Alocar funcionário** ao projeto:

```bash
curl -X POST http://localhost:8080/api/projects/1/members \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d "{\"memberExternalId\":2}"
```

4. **Atualizar status** (respeitando a sequência):

```bash
curl -X PATCH http://localhost:8080/api/projects/1/status \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"ANALISE_REALIZADA\"}"
```

5. **Relatório do portfólio**:

```bash
curl http://localhost:8080/api/reports/portfolio -u admin:admin123
```

## Regras de negócio implementadas

- CRUD de projetos com classificação de risco dinâmica (BAIXO, MÉDIO, ALTO)
- Transição de status sequencial (sem pular etapas); `CANCELADO` a qualquer momento
- Bloqueio de exclusão em status `INICIADO`, `EM_ANDAMENTO` e `ENCERRADO`
- Membros apenas via API externa mockada; alocação somente de `funcionario`
- Entre 1 e 10 membros por projeto; máximo 3 projetos ativos por membro
- Relatório resumido do portfólio
- Paginação e filtros na listagem de projetos
- Tratamento global de exceções
- Segurança básica com Spring Security (usuário em memória)

## Testes

```bash
mvn test
```

Relatório de cobertura JaCoCo: `target/site/jacoco/index.html`

O build falha se a cobertura de **linhas** do pacote `com.portfolio.service` ficar abaixo de **70%** (regra configurada no `pom.xml`).

Testes unitários do pacote `service`:

| Classe | Teste |
|--------|-------|
| `RiskCalculator` | `RiskCalculatorTest` |
| `ProjectStatusValidator` | `ProjectStatusValidatorTest` |
| `ProjectMemberValidator` | `ProjectMemberValidatorTest` |
| `MemberService` | `MemberServiceTest` |
| `ProjectService` | `ProjectServiceTest` |
| `PortfolioReportService` | `PortfolioReportServiceTest` |

## Estrutura do projeto

```
src/main/java/com/portfolio/
├── config/          # Security, OpenAPI, RestTemplate
├── domain/          # Entidades e enums
├── exception/       # Handler global
├── integration/     # API externa mockada e client
├── mapper/          # MapStruct
├── repository/      # JPA repositories e specifications
├── service/         # Regras de negócio
└── web/             # Controllers e DTOs
```

## Tecnologias

- Spring Boot 3.2
- Spring Data JPA + Hibernate
- PostgreSQL
- Spring Security
- Springdoc OpenAPI (Swagger)
- MapStruct + Lombok
- JUnit 5 + Mockito + AssertJ
- JaCoCo
