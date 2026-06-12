# CLAUDE.md

Guia para trabalhar neste repositório. Aplicação web de gerenciamento de notas com categorização por tipo, expondo interface Thymeleaf e API REST documentada.

## Stack

- **Spring Boot 4.1.0** (Java 25, empacotamento WAR)
- **MySQL 8** — banco `nota_db` em `localhost:3306` (root/mysql)
- **Hibernate ORM 7** (Spring Data JPA)
- **Thymeleaf** — interface web (MVC), com layout compartilhado por fragments
- **Tailwind CSS 4** — estilos, compilados via Node no build Maven (ver seção Frontend)
- **springdoc-openapi 3.0.3** — Swagger UI / OpenAPI 3.1
- **Flyway 12.4.0** — versionamento do schema
- **Lombok** — redução de boilerplate (`@Data`, `@RequiredArgsConstructor`)

## Como rodar

Pré-requisito: MySQL ativo em `localhost:3306` com credenciais root/mysql.

```bash
./mvnw spring-boot:run        # sobe a aplicação na porta 8080
./mvnw clean spring-boot:run  # use clean ao remover/renomear classes (limpa target/)
```

A aplicação usa `spring-boot-devtools`; mudanças em arquivos recompilados disparam restart automático. Ao **remover** uma classe, rode `clean` — o `.class` antigo persiste em `target/` e o devtools não o apaga.

O CSS do Tailwind é gerado automaticamente pelo `frontend-maven-plugin` na fase `generate-resources` (o `./mvnw` instala um Node local e roda `npm run build:css`). Para iterar no CSS sem reiniciar o Maven, rode em paralelo:

```bash
npm run watch:css   # recompila src/main/tailwind/input.css → static/css/app.css ao salvar
```

## Endpoints

A aplicação tem dois conjuntos de endpoints servidos pelos mesmos controllers:

| Conjunto | Caminho base | Descrição |
|---|---|---|
| MVC (Thymeleaf) | `/notas`, `/tipos` | Páginas HTML com CRUD via formulários |
| REST (JSON) | `/api/notas`, `/api/tipos` | API REST (GET/POST/PUT/DELETE) |
| Swagger UI | `/swagger-ui/index.html` | Documentação interativa |
| OpenAPI JSON | `/v3/api-docs` | Especificação OpenAPI 3.1 |

Os endpoints MVC seguem o padrão: `GET /` (listar), `GET /nova|/novo` (formulário criar), `GET /editar/{id}`, `POST /salvar`, `GET /excluir/{id}` (redireciona).

As listas aceitam filtro server-side por query params: `GET /notas?busca=<titulo>&tipoId=<id>` e `GET /tipos?busca=<nome>`. A busca em branco é normalizada para `null` no service (retorna tudo).

## Arquitetura

```
com.example.nota
├── config/         TipoNotaConverter
├── controller/     NotaController, TipoNotaController
├── model/          Nota, TipoNota
├── repository/     NotaRepository, TipoNotaRepository
└── service/        NotaService, TipoNotaService
```

### Convenções importantes

- **Um controller por entidade de domínio.** Cada controller (`NotaController`, `TipoNotaController`) reúne os endpoints MVC **e** REST da sua entidade, separados por seções comentadas (`// ---------- MVC ----------` / `// ---------- REST ----------`). NÃO criar classes `*RestController` separadas — elas foram consolidadas de propósito.
  - A classe usa `@Controller` (não `@RestController`); cada método REST recebe `@ResponseBody`.
  - Não há `@RequestMapping` no nível da classe — cada método declara o path completo, pois os prefixos diferem (`/notas` vs `/api/notas`).
  - Métodos REST levam prefixo `api` no nome (`apiListar`, `apiBuscar`, `apiCriar`, `apiAtualizar`, `apiExcluir`) para não colidir com os métodos MVC homônimos.

- **`TipoNotaConverter`** (`config/`) é um `Converter<String, TipoNota>` registrado como `@Component`. Converte o `id` enviado pelo `<select>` do formulário na entidade `TipoNota` durante o binding MVC. Sem ele, `POST /notas/salvar` falha ao montar o objeto.

- **Camada de serviço** encapsula a lógica. `TipoNotaService.excluir()` lança `IllegalStateException` se houver notas vinculadas ao tipo (`notaRepository.existsByTipoNotaId`); o controller MVC traduz isso em flash attribute `erro`, e o REST em HTTP 409. `buscarPorId` lança `IllegalArgumentException` quando não encontra.

## Princípios de design

Escreva o código seguindo **arquitetura limpa** e mantendo **baixa complexidade ciclomática**.

### Arquitetura limpa

- **Respeite a separação de camadas** e a direção das dependências: `controller → service → repository → model`. Controllers nunca acessam o repositório direto; toda regra de negócio vive no service.
- **Controllers finos**: apenas recebem a requisição, delegam ao service e devolvem view/resposta. Sem lógica de domínio.
- **Repositories** só fazem acesso a dados (interfaces Spring Data). Sem regra de negócio.
- **Entidades de domínio** (`model/`) não dependem de detalhes de infraestrutura ou da camada web.
- Nomes revelam intenção; cada classe e método tem uma única responsabilidade.

### Baixa complexidade ciclomática

- **Métodos curtos e com um só propósito.** Se um método precisa de comentários para separar etapas, provavelmente são métodos distintos.
- **Reduza ramificações**: prefira *early return* a `if/else` aninhados; evite condicionais profundas e `switch` longos.
- **Extraia** a lógica de decisão repetida para métodos auxiliares bem nomeados (ex.: `resolverTipoNota` em `NotaController`).
- Como referência prática, busque manter a complexidade ciclomática de cada método **≤ 5**. Ao ultrapassar, refatore antes de seguir.
- Trate erros pela camada de serviço com exceções específicas (ver `IllegalStateException`/`IllegalArgumentException` acima) em vez de espalhar verificações condicionais pelos controllers.

## Frontend (Thymeleaf + Tailwind)

Interface server-rendered. **Não há framework JS** — apenas HTML gerado no servidor estilizado com Tailwind.

### Pipeline de build

- **`package.json`** (raiz): scripts `build:css` (minificado, usado no build) e `watch:css` (dev).
- **Entrada:** `src/main/tailwind/input.css` — Tailwind v4 *CSS-first*. Define tokens em `@theme` (cores, fontes, `--animate-fade-in`) e as classes de componente em `@layer components`. `@source "../resources/templates"` garante que o purge escaneie os templates.
- **Saída:** `src/main/resources/static/css/app.css` (servido em `/css/app.css`). É **gerado** — está no `.gitignore`, nunca edite à mão.
- **Maven:** `frontend-maven-plugin` instala Node local e roda o build no `generate-resources`. `node_modules/` e `node/` ficam no `.gitignore`.

### Layout e componentes

- **`templates/layout/base.html`** — fragment `page(titulo, active, conteudo)` com `<head>` (fontes Google + `/css/app.css`), header/nav (destaca a rota via `active`) e slot de conteúdo. Cada página faz `th:replace="~{layout/base :: page(<titulo>, '<active>', ~{::content})}"` e define seu corpo num fragmento `content`. **Sem layout-dialect** — é recurso nativo do Thymeleaf 3.1.
- **Estética:** editorial "papel" — base neutra quente (stone), tinta quase preta, **um tom de destaque âmbar/ocre**. Fontes: Fraunces (títulos), Hanken Grotesk (corpo), JetBrains Mono (datas/IDs).
- **Classes de componente** (em `input.css`, use no HTML em vez de repetir utilities): `.shell`, `.card`/`.card-pad`, `.btn` + variantes `.btn-accent`/`.btn-ghost`/`.btn-danger` (+ `.btn-sm`), `.table`/`.table-wrap`, `.form-input`/`.form-textarea`/`.form-label`/`.field`, `.badge`/`.badge-accent`, `.alert`/`.alert-danger`, `.empty`, `.page-title`/`.page-subtitle`, `.lembrete-vencido`.
  - **Variantes não embutem a base** (limitação do `@apply` no Tailwind v4): use em conjunto, ex.: `class="btn btn-accent"`, `class="form-input form-textarea"`, `class="alert alert-danger"`.

## Modelo de dados

**Nota** (`notas`): `id`, `titulo` (obrigatório, máx 200), `conteudo` (TEXT), `dataCriacao` (`@CreationTimestamp`, não atualizável), `dataLembrete` (opcional, `@DateTimeFormat`), `tipoNota` (`@ManyToOne(optional = false)` — obrigatório).

**TipoNota** (`tipos_nota`): `id`, `nome` (obrigatório, único, máx 50). Tipos padrão: PESSOAL, TRABALHO, ESTUDO, OUTRO.

Na lista de notas, linhas com `dataLembrete <= agora` recebem a classe CSS `lembrete-vencido` (linha em âmbar com borda lateral de destaque).

## Banco de dados / Flyway

O schema é gerenciado **exclusivamente pelo Flyway** — `spring.jpa.hibernate.ddl-auto=validate` (Hibernate valida, nunca altera). Migrations em `src/main/resources/db/migration/`:

- `V1__create_tables.sql` — cria `tipos_nota` e `notas`
- `V2__insert_tipos_default.sql` — insere os 4 tipos padrão

Para adicionar mudanças de schema, crie um novo arquivo `V{n}__descricao.sql` — **nunca edite migrations já aplicadas**. Os seeds de dados também ficam em migrations (não use `CommandLineRunner`).

`spring.flyway.baseline-on-migrate=true` permite operar sobre um banco pré-existente (baseline na V1).

## Notas sobre Spring Boot 4.x

A versão 4.x modularizou autoconfigurações; ao adicionar integrações, atente-se a:

- **Flyway** exige o starter dedicado `spring-boot-starter-flyway` (a autoconfiguração saiu do core para `org.springframework.boot.flyway.autoconfigure`). Só `flyway-mysql` não basta.
- **Jackson 3.x**: internamente o pacote é `tools.jackson.*`. A propriedade `spring.jackson.serialization.write-dates-as-timestamps` foi removida — para formatar datas, use anotações nos campos. `LocalDateTime` já serializa como string ISO por padrão.
- Web MVC usa o starter `spring-boot-starter-webmvc`.
