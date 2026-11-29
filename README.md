# APA Medical — Member Benefit Pre-Authorization Service

A full-stack service for APA's Medical line to manage **pre-authorization requests**. A
provider submits a pre-auth for a planned procedure, an assessor approves an amount or declines
it, and every approval is checked against — and consumes — the member's annual benefit limit.
The benefit ledger stays consistent across the full request lifecycle (approve, cancel, utilise).

- **Backend** — Spring Boot REST API (`/api/v1`), server-side validation, lifecycle state
  machine, and cross-entity benefit bookkeeping.
- **Frontend** — Vue 3 installable PWA: pre-auth list, create/edit form, and a detail view with
  lifecycle-gated actions.

---

## Tech stack

### Frontend
| Tech | Version | Role |
|------|---------|------|
| Vue | 3.5 | UI framework |
| Vite | 8 | Build tool / dev server |
| TypeScript | ~6 | Typing |
| Tailwind CSS | v4 (CSS-first `@theme`) | Styling + APA design tokens |
| shadcn-vue | 2.9 | UI component primitives |
| Pinia | 4 | State management |
| vue-router | 5 | Routing |
| axios | 1 | HTTP client (unwraps the `ApiResponse` envelope) |
| vite-plugin-pwa | 2 | Installable PWA (manifest + service worker) |
| lucide-vue-next | — | Icons |

### Backend
| Tech | Version | Role |
|------|---------|------|
| Java | 21 | Language |
| Spring Boot | 4.2.0 | Application framework |
| Spring Data JPA | (Boot-managed) | Persistence / ORM |
| springdoc-openapi | 3.2.1 | Swagger UI / API docs |
| PostgreSQL | driver (runtime) | Primary database |
| H2 | runtime | In-memory fallback profile |
| Lombok | — | Boilerplate (getters/setters) |
| Spring Boot Actuator | (Boot-managed) | Health endpoint |

---

## Prerequisites

- **Java 21** (`java -version`)
- **Node 20+** (project tested on Node 24) and npm
- **PostgreSQL** running locally on `localhost:5432` (or use the H2 fallback profile — no DB setup)

---

## Getting started

### 1. Backend (`backend/`)

**Option A — PostgreSQL (default profile).** Create the database once:

```sql
-- psql
CREATE DATABASE apa_assessment;
```

The default datasource (in `src/main/resources/application.yaml`) points at
`jdbc:postgresql://localhost:5432/apa_assessment` with `postgres` / `postgres`. Adjust the
`username` / `password` there to match your local install, then run:

```bash
cd backend
./mvnw spring-boot:run           # Windows: mvnw.cmd spring-boot:run
```

**Option B — H2 in-memory (no database setup).** Good for a quick look or if Postgres is blocked:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

On first start a **data seeder** populates 12 members (across all schemes/statuses) and 17
pre-authorizations spanning every lifecycle state, so lists, pagination, and filters are
immediately demonstrable.

**Runnable build:**

```bash
./mvnw clean package          # -> backend/target/*.jar
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

- API base: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

### 2. Frontend (`frontend/`)

```bash
cd frontend
npm install
npm run dev                    # http://localhost:5173
```

The dev server proxies nothing — it calls the backend directly at
`http://localhost:8080/api/v1` (override with `VITE_API_BASE_URL` in a `.env` if needed).

Production build / preview:

```bash
npm run build                 # -> frontend/dist/ (PWA)
npm run preview               # serves the built app on http://localhost:4173
```

### Installing the PWA on another device

PWA install needs a **secure context** (HTTPS or `localhost`). `npm run dev` disables the service
worker, and a phone hitting `http://<LAN-IP>:4173` is not secure, so it won't install. Expose the
running `npm run preview` over an HTTPS tunnel with **cloudflared**:

```bash
# install cloudflared
#   Windows:  winget install --id Cloudflare.cloudflared
#   macOS:    brew install cloudflared
# then, with `npm run preview` running on 4173:
cloudflared tunnel --url http://localhost:4173
```

Open the printed `https://*.trycloudflare.com` URL on the device → Chrome ⋮ → *Install app*.
(Vite `preview.allowedHosts` is already set to `true` so the tunnel host is accepted.) Avoid
ngrok's free tier here — its interstitial page breaks `/manifest.webmanifest` and `/sw.js`.

---

## Key dependencies

- **PostgreSQL** — primary persistence; H2 provides a zero-setup fallback profile.
- **Spring Data JPA** — repositories + `JpaSpecificationExecutor` powering server-side
  search / filter / sort / pagination.
- **springdoc-openapi** — auto-generated, browsable API docs at `/swagger-ui.html`.
- **shadcn-vue** — accessible UI primitives (Button, Dialog, Select, Table, Badge…) styled with
  the APA design system.
- **Pinia** — per-entity stores owning list query state + async actions; views stay thin.
- **vite-plugin-pwa** — manifest + auto-updating service worker for an installable app.

---

## API documentation

Interactive Swagger UI: **`http://localhost:8080/swagger-ui.html`**

Core endpoints (every response uses the shared `ApiResponse<T>` envelope):

| Method | Path | Purpose |
|--------|------|---------|
| `GET` | `/api/v1/pre-authorizations` | List — paginated + `search` + `status`/`scheme` filters + `sort` |
| `POST` | `/api/v1/pre-authorizations` | Create (member must be ACTIVE) |
| `GET` | `/api/v1/pre-authorizations/{id}` | Get one |
| `PUT` | `/api/v1/pre-authorizations/{id}` | Edit (only while PENDING) |
| `PATCH` | `/api/v1/pre-authorizations/{id}/status` | Lifecycle transition (approve / decline / cancel / utilise) |
| `GET` | `/api/v1/members` | List members (read-only) |
| `GET` | `/api/v1/members/{id}` | Get one member |

**Lifecycle:** `PENDING → APPROVED | DECLINED | CANCELLED`, `APPROVED → UTILISED | CANCELLED`;
`DECLINED`, `UTILISED`, `CANCELLED` are terminal. Illegal transitions return **409** (distinct
from a plain **400** validation error). Approving consumes the member's benefit; cancelling an
approved pre-auth returns it. A `@Version` optimistic lock on the member guards the benefit ledger
against concurrent approvals.

---

## AI-assisted development — how the agent was steered & verified

This system was built with **Claude Code (Opus)** under deliberate control, not free-form prompting.

**Control instruments:**
- **`CLAUDE.md`** — the committed operating manual pinning conventions (package-by-feature, the
  `ApiResponse<T>` / `PageResponse<T>` envelopes, `GlobalExceptionHandler`, mandatory
  list pagination/search/filter/sort, the APA design system, and the Phase-1-before-Phase-2
  discipline). The agent re-read it before starting development.
- **Skills** — the `frontend-design` skill was loaded before any UI work to drive hierarchy,
  restraint, and layout within the pinned APA brand (navy `#19345f`, red accent used sparingly).
- **Scope gating** — Phase 1 scope (and explicit assumptions: fixed provider, per-year reference
  sequence, 409 for illegal transitions, PENDING-only edit) was confirmed with the human *before*
  coding rather than guessed.
- **`/code-review`** on the diff and **milestone commits** form the audit trail.

**A concrete catch/correct:** the list endpoints first returned 400 (`"Other specification must
not be null"`). During backend verification (hitting the endpoints with real requests), the agent
reproduced it, read the error body + backend log, and traced it to the JPA `Specification`
helpers returning `null` when a filter was absent — which `Specification.allOf(...)` rejects. The
fix was to return an always-true `cb.conjunction()` instead of `null`. Caught by *running and
verifying*, not by assuming the first version worked.

---

## Project structure

```
mock-assessment_02/
├── backend/                     # Spring Boot API
│   └── src/main/java/com/apa/backend/
│       ├── common/              # BaseEntity, ApiResponse, PageResponse, exceptions
│       ├── config/              # CORS, OpenAPI, JPA auditing, DataSeeder
│       ├── member/              # entity · enums · repository · dto · service · controller
│       └── preauth/             # entity · enums · repository · dto · service · controller
├── frontend/                    # Vue 3 PWA
│   └── src/
│       ├── api/                 # axios instance + per-entity API modules
│       ├── types/               # ApiResponse/PageResponse + domain types
│       ├── stores/              # Pinia stores (preauth, member, toast)
│       ├── components/          # AppShell, DataTable, StatusBadge, EmptyState, ui/ (shadcn-vue)
│       └── views/               # PreAuth list/form/detail, Members list
├── CLAUDE.md                    # agent operating manual
└── README.md
```
