# Nota

Aplicação web de gerenciamento de notas com categorização por tipo. Oferece uma interface web (Thymeleaf) e uma API REST documentada (Swagger), ambas servidas pelos mesmos controllers.

## Funcionalidades

- CRUD de **notas** (título, conteúdo, data de criação, lembrete e tipo)
- CRUD de **tipos de nota** (categorias como PESSOAL, TRABALHO, ESTUDO, OUTRO)
- **Filtro server-side** nas listas (busca por título/nome e por tipo)
- Destaque visual para notas com **lembrete vencido**
- Proteção de integridade: não permite excluir um tipo que possui notas vinculadas
- **API REST** em `/api/**` documentada via Swagger UI / OpenAPI 3.1

## Stack

- **Spring Boot 4.1** (Java 25, empacotamento WAR)
- **MySQL 8** + **Hibernate ORM 7** (Spring Data JPA)
- **Flyway 12.4** — versionamento do schema
- **Thymeleaf** — interface web server-rendered, com layout compartilhado por fragments
- **Tailwind CSS 4** — estilos, compilados via Node no build Maven
- **springdoc-openapi 3.0.3** — Swagger UI / OpenAPI 3.1
- **Lombok** — redução de boilerplate

## Pré-requisitos

- JDK 25
- MySQL 8 ativo em `localhost:3306` com credenciais `root` / `mysql` (o banco `nota_db` é criado automaticamente)
- Node não é necessário no sistema: o build Maven instala um Node local para compilar o CSS

## Como rodar

```bash
./mvnw spring-boot:run        # sobe a aplicação na porta 8080
./mvnw clean spring-boot:run  # use clean ao remover/renomear classes
```

A aplicação fica disponível em `http://localhost:8080`.

O CSS do Tailwind é gerado automaticamente pelo `frontend-maven-plugin` durante o build. Para iterar no CSS sem reiniciar o Maven:

```bash
npm install        # apenas na primeira vez
npm run watch:css  # recompila o CSS ao salvar src/main/tailwind/input.css
```

## Endpoints

| Conjunto | Caminho base | Descrição |
|---|---|---|
| MVC (Thymeleaf) | `/notas`, `/tipos` | Páginas HTML com CRUD via formulários |
| REST (JSON) | `/api/notas`, `/api/tipos` | API REST (GET/POST/PUT/DELETE) |
| Swagger UI | `/swagger-ui/index.html` | Documentação interativa |
| OpenAPI JSON | `/v3/api-docs` | Especificação OpenAPI 3.1 |

As listas aceitam filtro por query params: `GET /notas?busca=<titulo>&tipoId=<id>` e `GET /tipos?busca=<nome>`.

## Estrutura

```
com.example.nota
├── config/         TipoNotaConverter
├── controller/     NotaController, TipoNotaController  (MVC + REST por entidade)
├── model/          Nota, TipoNota
├── repository/     NotaRepository, TipoNotaRepository
└── service/        NotaService, TipoNotaService

src/main/resources/
├── db/migration/   migrations Flyway (V1, V2...)
├── templates/      Thymeleaf (layout/ + notas/ + tipos/)
└── static/css/     app.css (gerado pelo Tailwind)

src/main/tailwind/  input.css (fonte do Tailwind)
```

## Banco de dados

O schema é gerenciado **exclusivamente pelo Flyway** (`ddl-auto=validate`). As migrations ficam em `src/main/resources/db/migration/`:

- `V1__create_tables.sql` — cria `tipos_nota` e `notas`
- `V2__insert_tipos_default.sql` — insere os tipos padrão

Para mudanças de schema, crie um novo arquivo `V{n}__descricao.sql` — nunca edite migrations já aplicadas.

## Documentação para contribuir

Veja [CLAUDE.md](CLAUDE.md) para convenções de arquitetura, princípios de design e notas específicas do Spring Boot 4.x.
