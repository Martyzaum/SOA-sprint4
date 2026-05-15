# Sprint 4 — SOA & Web Services API

API REST construída com **Spring Boot 3.3** e **Java 21** que demonstra arquitetura orientada a serviços (SOA), princípios SOLID, autenticação stateless com **JWT + BCrypt**, documentação automática via **SpringDoc/OpenAPI** e testes automatizados (unitários + integração) com cobertura por **JaCoCo**.

---

## 1. Descrição do projeto

O projeto expõe um conjunto de Web Services REST para um domínio CRUD simples (**Produtos**) com gerenciamento de usuários e controle de acesso baseado em roles (`ADMIN`, `USER`). O foco da entrega é a **autenticação/autorização** e a separação em camadas (`controller` → `service` → `repository`), com lógica de negócio encapsulada em **serviços com interface** (Dependency Inversion).

Funcionalidades expostas:

- Registro público de usuário (`POST /api/auth/register`).
- Login com emissão de JWT (`POST /api/auth/login`).
- Endpoints protegidos por Bearer JWT em `Authorization: Bearer <token>`.
- CRUD completo de **produtos** com paginação e busca por nome — escrita restrita a `ADMIN`.
- Console H2 (`/h2-console`) e Swagger UI (`/swagger-ui.html`) embarcados.

---

## 2. Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 (LTS) |
| Framework | Spring Boot 3.3.5 |
| Build | Maven 3.9+ |
| Web | spring-boot-starter-web |
| Persistência | spring-boot-starter-data-jpa + Hibernate |
| Validação | Jakarta Bean Validation |
| Segurança | Spring Security + jjwt 0.12.6 + BCryptPasswordEncoder |
| Banco (dev) | H2 em arquivo (`./data/sprint4`) |
| Banco (test) | H2 in-memory |
| Migrations | Flyway |
| Documentação API | SpringDoc OpenAPI 2.6 (Swagger UI) |
| Testes | JUnit 5 + Mockito + Spring Boot Test + Spring Security Test |
| Cobertura | JaCoCo |
| Boilerplate | Lombok |

---

## 3. Pré-requisitos

- **JDK 21** (`java -version` → 21.x).
- **Maven 3.9+** (`mvn -version`).

Nenhum banco precisa ser instalado: o H2 é embarcado e cria o arquivo `./data/sprint4.mv.db` automaticamente.

---

## 4. Como rodar a aplicação

```bash
# clonar / entrar na pasta
cd sprint4-soa-api

# subir a API (porta 8080)
mvn spring-boot:run

# ou em outra porta:
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

Ao iniciar, a app:

1. Roda as **migrations Flyway** (`V1__create_users.sql`, `V2__create_products.sql`).
2. Cria automaticamente o usuário seed **`admin@sprint4.local` / `Admin@123`** com role `ADMIN` (se não existir).
3. Habilita o **Swagger UI** em `http://localhost:8080/swagger-ui.html`.
4. Habilita o **console H2** em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/sprint4`, user `sa`, senha vazia).

---

## 5. Como rodar os testes

```bash
# apenas testes unitários (Mockito puro)
mvn test

# unitários + integração (MockMvc + H2 in-memory) + relatório JaCoCo
mvn verify
```

Após `mvn verify`, o relatório de cobertura fica em:

```
target/site/jacoco/index.html
```

A suíte cobre:

- **JwtServiceTest** — geração, extração de subject, expiração e validação contra chave estrangeira.
- **AuthServiceTest** — fluxo de register (com `ArgumentCaptor` confirmando BCrypt e role USER) e login (delegando ao `AuthenticationManager`).
- **UserServiceTest** / **ProductServiceTest** — regras de negócio com Mockito.
- **AuthControllerIT** — end-to-end de `/register` e `/login` (happy path, e-mail duplicado, validação, credenciais inválidas).
- **ProductControllerIT** — CRUD com tokens reais para ADMIN e USER, validando 201/403/204/404.
- **SecurityFlowIT** — `401` sem token, `401` para JWT malformado, `200` no Swagger público.

---

## 6. Documentação interativa (Swagger / OpenAPI)

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

No Swagger UI, clique em **Authorize** (canto superior direito) e cole apenas o JWT obtido em `/api/auth/login` (sem o prefixo `Bearer`). Os endpoints protegidos passam a aceitar o token automaticamente.

---

## 7. Endpoints

| Método | Rota | Auth | Role |
|---|---|---|---|
| POST | `/api/auth/register` | público | – |
| POST | `/api/auth/login` | público | – |
| GET  | `/api/users/me` | Bearer | qualquer |
| GET  | `/api/users` | Bearer | `ADMIN` |
| GET  | `/api/products?search=&page=&size=` | Bearer | qualquer |
| GET  | `/api/products/{id}` | Bearer | qualquer |
| POST | `/api/products` | Bearer | `ADMIN` |
| PUT  | `/api/products/{id}` | Bearer | `ADMIN` |
| DELETE | `/api/products/{id}` | Bearer | `ADMIN` |

---

## 8. Exemplos `curl`

```bash
# 1) registrar um usuário comum
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"Marty","email":"marty@x.com","password":"Senha@123"}'

# 2) login como admin (seed)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@sprint4.local","password":"Admin@123"}' \
  | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")

# 3) ADMIN cria produto
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Caneca Codako","description":"300ml","price":29.90,"stock":10}'

# 4) listar produtos (qualquer autenticado)
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products?page=0&size=20&search=caneca"

# 5) buscar dados do usuário logado
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/users/me

# 6) USER tentando criar produto → 403
USER_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"marty@x.com","password":"Senha@123"}' \
  | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
curl -i -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $USER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"x","price":1,"stock":1}'
```

---

## 9. Fluxo de autenticação

```
┌─────────┐  POST /api/auth/register       ┌───────────────────┐
│ Cliente │ ─────────────────────────────▶ │  AuthController   │
└─────────┘                                └─────────┬─────────┘
                                                     │ delega
                                                     ▼
                                            ┌───────────────────┐
                                            │  AuthServiceImpl  │
                                            │ - existsByEmail   │
                                            │ - BCrypt.encode   │
                                            │ - userRepo.save   │
                                            │ - JwtService.gen  │
                                            └───────────────────┘
                                                     │ retorna { token, user }
                                                     ▼
                                            ┌───────────────────┐
                                            │  Cliente recebe   │
                                            │  JWT (HS512)      │
                                            └───────────────────┘

Próximas chamadas:
GET /api/... + header Authorization: Bearer <jwt>
              │
              ▼
┌──────────────────────────────┐
│ JwtAuthenticationFilter      │ ─ extrai Bearer, valida assinatura/expiração,
│ (OncePerRequestFilter)       │   carrega UserDetails, popula SecurityContext.
└──────────────────────────────┘
              │
              ▼
┌──────────────────────────────┐
│ @PreAuthorize("hasRole(...)")│ ─ autoriza por role ADMIN/USER.
└──────────────────────────────┘
              │
              ▼
       Controller → Service → Repository

Sem token / inválido: JwtAuthenticationEntryPoint → 401 { ApiError }
Sem role suficiente : AccessDeniedHandler default → 403 { ApiError }
```

---

## 10. Estrutura de pastas

```
sprint4-soa-api/
├── pom.xml                              # Maven, Spring Boot 3.3.5, JaCoCo, failsafe
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/codako/sprint4/
│   │   │   ├── Sprint4SoaApiApplication.java   # @SpringBootApplication + seed admin
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java         # filtros, AuthManager, @EnableMethodSecurity
│   │   │   │   └── OpenApiConfig.java          # bean OpenAPI + SecurityScheme bearer
│   │   │   ├── security/
│   │   │   │   ├── JwtService.java (interface) + JwtServiceImpl.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   │   ├── CustomUserDetailsService.java
│   │   │   │   └── SecurityUser.java
│   │   │   ├── auth/                           # módulo de autenticação
│   │   │   ├── user/                           # módulo de usuários
│   │   │   ├── product/                        # módulo de produtos (CRUD)
│   │   │   └── exception/                      # ApiError + @RestControllerAdvice
│   │   └── resources/
│   │       ├── application.yml                 # H2 file + Flyway + JWT
│   │       └── db/migration/V1__*, V2__*.sql   # Flyway
│   └── test/
│       ├── java/com/codako/sprint4/
│       │   ├── auth/AuthServiceTest.java          (Mockito)
│       │   ├── user/UserServiceTest.java          (Mockito)
│       │   ├── product/ProductServiceTest.java    (Mockito)
│       │   ├── security/JwtServiceTest.java       (Mockito)
│       │   └── integration/
│       │       ├── AuthControllerIT.java          (@SpringBootTest + MockMvc)
│       │       ├── ProductControllerIT.java       (@SpringBootTest + MockMvc)
│       │       └── SecurityFlowIT.java
│       └── resources/application-test.yml         (H2 in-memory)
└── data/                                # criado em runtime (H2 file, ignorado no .gitignore)
```

Cada pacote de domínio segue a mesma estrutura: `controller/` (HTTP), `service/` (interface + impl, regra de negócio), `repository/` (Spring Data JPA), `entity/` (modelo JPA) e `dto/` (records imutáveis de entrada/saída).

---

## 11. Como cada critério da rubrica é atendido

| Critério (peso) | Onde foi feito |
|---|---|
| **SOLID + camadas (25%)** | Interfaces de service (`AuthService`, `JwtService` etc.) + impls. Injeção de dependência via construtor (`@RequiredArgsConstructor`). `OncePerRequestFilter` e `UserDetailsService` demonstrando polimorfismo/dispatch dinâmico. `@RestControllerAdvice` com handlers polimórficos. |
| **Segurança & auth (20%)** | `SessionCreationPolicy.STATELESS`. `JwtAuthenticationFilter` rodando antes de `UsernamePasswordAuthenticationFilter`. Tokens HS512 com `jjwt 0.12`. Senhas em `BCryptPasswordEncoder`. `@PreAuthorize` em endpoints sensíveis. `JwtAuthenticationEntryPoint` devolvendo 401. |
| **Regras como serviços (15%)** | Controllers só validam DTOs e delegam. Toda regra mora em `*ServiceImpl` (ex.: `AuthServiceImpl.register` valida unicidade + faz hash; `ProductServiceImpl.decrementStock` valida estoque). |
| **Swagger / OpenAPI (15%)** | `OpenApiConfig` define `OpenAPI` com `Info`, `SecurityScheme` Bearer. Controllers usam `@Tag`, endpoints usam `@Operation` + `@ApiResponse`. DTOs com `@Schema`. |
| **Testes (15%)** | 20 unitários (Mockito) + 12 integração (MockMvc + H2). Cobertura mensurada por JaCoCo (`target/site/jacoco/index.html`). |
| **README (10%)** | Este arquivo. |

---

## 12. Variáveis de ambiente úteis

| Variável | Default | Propósito |
|---|---|---|
| `SERVER_PORT` | `8080` | Porta HTTP da API |
| `APP_JWT_SECRET` | (placeholder em yml) | Segredo base64 HS512 — **trocar em produção** |
| `APP_JWT_EXPIRATION_MS` | `3600000` (1h) | Tempo de vida do JWT |
| `APP_ADMIN_SEED_ENABLED` | `true` | Liga/desliga criação do admin seed |

Exemplo:

```bash
APP_JWT_SECRET=$(openssl rand -base64 48) \
APP_JWT_EXPIRATION_MS=7200000 \
mvn spring-boot:run
```

---

## 13. Limpando o banco (dev)

O H2 grava em `./data/sprint4.mv.db`. Para resetar:

```bash
rm -rf data/
mvn spring-boot:run
```

A próxima execução roda as migrations do zero e recria o admin seed.
