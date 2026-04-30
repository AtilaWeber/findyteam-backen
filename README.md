
# FindyTeam Backend (Quarkus + Oracle + Liquibase)

Esqueleto inicial do backend do projeto **FindyTeam** para apoiar um MVP com Java + Quarkus,
Hibernate ORM Panache e Liquibase. Inclui entidades e endpoints básicos para usuários, categorias,
clubes, eventos e aulas.

> **Status**: projeto-base gerado em 2025-11-06 20:28 (UTC).  
> Ajuste as versões no `pom.xml` conforme seu ambiente.

## Stack
- Java 17+
- Quarkus (RESTEasy Reactive, Panache, Jackson, CORS)
- Oracle (via JDBC)
- Liquibase
- JUnit + REST Assured (teste de fumaça)
- Dockerfile (modo JVM)

## Rodando local
1. Configure o banco Oracle e variáveis no `.env` (ou defina direto no `application.properties`).
2. Aplique as migrations Liquibase automaticamente ao subir.
3. Inicie:
   ```bash
   ./mvnw quarkus:dev
   ```
4. Teste a API:
   - `GET /api/health` → ping
   - `GET /api/categorias` → lista categorias
   - `POST /api/users` → cria usuário

## Build
```bash
./mvnw clean package
```
Artefato: `target/findyteam-backend-1.0.0-runner.jar`

## Docker (JVM)
```bash
docker build -f Dockerfile.jvm -t findyteam/backend:dev .
docker run --env-file .env -p 8080:8080 findyteam/backend:dev
```

## Estrutura
```
src/main/java/com/findyteam
  ├─ api/         # resources REST
  ├─ domain/      # entidades JPA (Panache)
  ├─ service/     # regras simples/DTO
  └─ infra/       # config, mapeamentos utilitários
src/main/resources
  ├─ application.properties
  └─ db/changelog # Liquibase
```

## Próximos passos sugeridos
- JWT/OIDC (Keycloak) para autenticação.
- Pagamentos (integração de professores/clubes).
- Observabilidade (metrics, logs estruturados).
- CI/CD (GitHub Actions).
- Testcontainers para testes de integração.
