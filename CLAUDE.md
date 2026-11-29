# APA Practical Assessment — Agent Operating Manual

> This file is the single source of truth for building the assessment system fast and correctly.
> Read it fully before writing any code. It is tuned for a **45-minute timed full-stack build**.

---

## 0. FILL THIS IN FIRST (first 5 minutes, from the live prompt)

```
APP_NAME:            <e.g. apa-claims-tracker>
DOMAIN_ONE_LINER:    <what the system does, one sentence>
PRIMARY_ENTITY:      <e.g. Claim>              (the noun the whole app revolves around)
SUPPORTING_ENTITIES: <e.g. Claimant, Policy>   (0-2 more; resist adding more)
CORE_USER_ACTIONS:   <e.g. create claim, list claims, update status, filter by status>
MUST-HAVE RULES:     <validation / business rules stated in the prompt>
AUTH REQUIRED?:      <yes/no — only add security if explicitly asked>
```

**Rule:** Everything the prompt explicitly asks for is Phase 1. Everything you *think* would be nice is Phase 2. Do not invent scope.

---

## 1. OPERATING MODE — TWO PHASES (non-negotiable)

### Phase 1 — Make it WORK end-to-end (minutes 0–35)
A complete vertical slice for the core feature: **DB → Entity → Repository → Service → Controller → OpenAPI → Vue view → form → list → it actually works in the browser.**
Phase 1 is DONE only when all of these are true:
- Every `CORE_USER_ACTION` works through the UI against the real backend.
- Server-side validation rejects bad input with a clean 400 + message.
- The happy path AND one invalid path are both demonstrated.
- No console errors in the browser, no 500s in the backend log.

**Do NOT start Phase 2 until Phase 1 passes the verification checklist (§8).**

### Phase 2 — Make it STAND OUT (minutes 37–45) — on a branch
```bash
git checkout -b feature/<standout>
```
Pick exactly ONE high-impact, low-risk feature that the prompt did *not* require. Good candidates (choose what fits the domain):
- Dashboard summary (counts by status) — one aggregate endpoint + cards.
- Status workflow with transitions + an audit trail.
- Optimistic UI + toast notifications.
- CSV export endpoint (+ the table's `exportable` toggle).
- Bulk actions via the table's `selectable` toggle.

(Note: server-side search/filter/sort/pagination is Phase 1 core — not a Phase 2 candidate.)
Implement, verify it works, commit. If it breaks and you can't fix in 3 min, `git checkout main` — never submit a broken main.

### Golden rules
- **Working > clever. Shipped > perfect.** A boring CRUD that works beats an ambitious thing that 500s.
- Build the thinnest vertical slice first, then widen. Never build all entities before testing one.
- **Commit after each green milestone (§9). COMMIT ONLY — NEVER `git push`. The human pushes.** Do not run `git push` or `gh repo create` under any circumstance. **No giant single commit** — a one-commit submission hides your process and is a senior red flag (see §9).
- **When unsure whether something is CORE (Phase 1) or ADDITIVE (Phase 2), STOP and ASK the human.** Do not guess scope. One quick question beats building the wrong thing.
- **Before building ANY UI, load the `senior-frontend-engineer` skill** (fallback: the `frontend-design` skill) and let it drive layout and polish. The scaffold gives you the shell; this skill makes the screens look senior — full-bleed content with **no wasted side gutters**, consolidated navigation (**a "New X" is an action button on the list, not a second nav item**), spacing, and visual hierarchy.
- **Style with Tailwind utility classes by default.** Only drop to CSS / a `<style>` block for genuinely complex styling that utilities can't express cleanly — keyframe animations, intricate multi-step transitions (e.g. the toast motion). Everyday layout, spacing, colour, and simple transitions stay in Tailwind.
- When stuck >2 min on a config/tooling issue, take the escape hatch (H2 profile, simpler component) and move on.

---

## 2. TIME BUDGET (keep an eye on the clock)

| Time        | Goal                                                              | Exit check |
|-------------|-------------------------------------------------------------------|------------|
| 0–5 min     | Read prompt, fill §0, sketch schema + endpoints                   | Entities & endpoint list written |
| 5–15 min    | Backend: entity→repo→service→controller→validation, seed data     | Swagger shows all endpoints, CRUD works in Swagger |
| 15–25 min   | Frontend: API layer, store, list view + create/edit form          | UI reads & writes through backend |
| 25–30 min   | End-to-end: happy path + invalid path, fix anything broken        | §8 checklist all green |
| 30–37 min   | Polish: branding, loading/empty/error states, README + AI note    | Looks like APA, no raw states |
| 37–45 min   | Phase 2 feature on a branch, verify, commit                       | Feature works or main restored |

---

## 3. TECH STACK (pinned — do not deliberate)

**Backend**
- Java **21**, Spring Boot **4.2.x** (current stable; the 3.5 line is EOL — Initializr no longer offers it), **Maven**.
- Starters (Boot 4 names): `spring-boot-starter-webmvc`, `data-jpa`, `validation`, `actuator`.
- DB driver: `postgresql` (runtime) + `com.h2database:h2` (runtime, fallback profile).
- API docs: `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.x` (the 3.x line targets Boot 4 / Spring 7; 2.8.x is Boot-3 only) → Swagger UI at `/swagger-ui.html`.
- `lombok` (optional, speeds up; if IDE/annotation issues, hand-write getters — don't fight it).
- `spring-boot-devtools` for hot reload.

**Frontend**
- Vue **3** + **Vite** + **TypeScript**.
- **Tailwind CSS v4** (CSS-first config via `@theme` + `@tailwindcss/vite`) + **shadcn-vue** (current CLI targets v4).
- `vue-router`, `pinia`, `axios`.
- `@vite-pwa/vite-plugin` (`vite-plugin-pwa`) → responsive **PWA** (manifest + service worker). PWA is an explicit requirement — don't skip the manifest.
- Forms: `vee-validate` + `zod` if time allows; otherwise simple reactive validation. Don't over-engineer.

**Database:** Local PostgreSQL (already installed — `localhost:5432`). **Fallback:** `h2` Spring profile — if anything blocks Postgres >2 min, run with the `h2` profile and keep moving.

**IDs & timestamps:** UUID primary keys (`GenerationType.UUID`) and `Instant` audit fields via a shared `BaseEntity` — see §4. Match the Jira project's conventions exactly.

---

## 4. BACKEND CONVENTIONS (mirror the Jira project)

Reference implementation to copy from: `C:\Users\X1 Carbon\Documents\ONESE PROJECTS\Learning Springboot\Jira`. The scaffold already ships the shared pieces below — reuse them, don't reinvent.

**Package layout** (`com.apa.<app>`) — **package-by-feature, with typed sub-packages inside each feature. This is NON-NEGOTIABLE:**
```
common/                 BaseEntity, response/ApiResponse, response/PageResponse,
                        exception/{GlobalExceptionHandler,ResourceNotFoundException,DuplicateResourceException}
config/                 JpaAuditingConfig, CorsConfig, OpenApiConfig, (SecurityConfig only if auth required), DataSeeder
<feature>/              controller/   ← REST controllers
                        service/      ← service interface + impl/ (…Impl)
                        repository/   ← JpaRepository interfaces + specification/ if specs grow
                        entity/       ← JPA entities
                        dto/          ← request/response records (+ mapper/ if used)
                        enums/        ← status/type enums
```

**Concrete example — a `preauth` feature must look like this, NOT a flat dump of files:**
```
preauth/
  controller/   PreAuthorizationController.java
  service/      PreAuthorizationService.java   impl/PreAuthorizationServiceImpl.java
  repository/   PreAuthorizationRepository.java   specification/PreAuthorizationSpecifications.java
  entity/       PreAuthorization.java
  dto/          CreatePreAuthRequest.java  ApprovePreAuthRequest.java  PreAuthResponse.java
  enums/        PreAuthStatus.java
```
> ❌ **Anti-pattern (do not do this):** 8–10 files — `PreAuthorization.java`, `PreAuthorizationController.java`, `PreAuthStatus.java`, `PreAuthResponse.java`, … — all sitting directly in `preauth/`. Every file lives in its **typed sub-package** (`controller/`, `service/`, `repository/`, `entity/`, `dto/`, `enums/`). Each additional entity (e.g. `member`) is its own feature package with the same internal structure. If a sub-package would have zero files for a given feature, omit it — don't create empty folders.

**Shared, non-negotiable building blocks (already scaffolded):**
- **`BaseEntity`** (`@MappedSuperclass`, `@EntityListeners(AuditingEntityListener.class)`): UUID `id` (`GenerationType.UUID`), `@CreatedDate Instant createdAt`, `@LastModifiedDate Instant updatedAt`. **Every entity extends this** — audit timestamps are global and automatic. Enabled by `JpaAuditingConfig` (`@EnableJpaAuditing`).
- **`ApiResponse<T>`** record `{ success, message, data, errors, timestamp }` with `success()` / `error()` factories. **EVERY controller method returns `ResponseEntity<ApiResponse<T>>`.** This is the standard body the frontend relies on — no raw entities, no bare lists, ever.
- **`PageResponse<T>`** record `{ content, page, size, totalElements, totalPages, first, last, sort }` — the standard shape for paginated lists, carried inside `ApiResponse.data`. The reusable frontend table binds to this exact shape.
- **`GlobalExceptionHandler`** (`@RestControllerAdvice`): `ResourceNotFoundException`→404, `DuplicateResourceException`→409, `MethodArgumentNotValidException`→400 (field errors as `"field: message"` list), fallback→500. All enveloped in `ApiResponse.error(...)`.

**Per core entity, build in this order — test each layer in Swagger before the next:**
1. **Entity** — `extends BaseEntity`, bean-validation (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Positive`). Use an `enum` for status fields. No manual id/timestamp fields.
2. **Repository** — `extends JpaRepository<Entity, UUID>, JpaSpecificationExecutor<Entity>` (the Specification executor powers search/filter). Derived queries (`findByStatus`, …) as needed.
3. **DTOs** — `CreateXRequest`, `UpdateXRequest`, `XResponse` (records). Validate request DTOs; never expose entities.
4. **Service** — interface + `…Impl`, **constructor injection**, `@Transactional` on writes. Business rules + `ResourceNotFoundException` / `DuplicateResourceException` here.
5. **Controller** — `@RestController @RequestMapping("/api/v1/<plural>")`. `@Valid @RequestBody` on writes. Status codes: 201 create, 200 read/update/delete-ack, 400 validation, 404 not found, 409 duplicate.

**LIST ENDPOINTS — MANDATORY on every `GET` collection (Phase 1 core, not optional):**
Server-side **pagination + search + sort + filtering**. Standard query params:
```
?page=0&size=10&sort=createdAt,desc&search=<text>&<field>=<value>   (e.g. &status=OPEN)
```
- `page`/`size`/`sort` → Spring `Pageable` (`@PageableDefault`).
- `search` → case-insensitive contains across the entity's key text fields, via a `Specification`.
- Contextual filters (e.g. `status`, date range) → optional `@RequestParam`, combined into the `Specification`.
- Return `ApiResponse<PageResponse<XResponse>>`. The frontend table drives all of these from the server.

**Cross-cutting (do once, early):**
- `CorsConfig`: allow `http://localhost:5173`, all methods/headers.
- `OpenApiConfig`: title/description so Swagger looks intentional.
- `DataSeeder` (`CommandLineRunner`, guarded by `if (repo.count()==0)`): 10–20 realistic rows so lists, pagination, and filters are demonstrable.

**application.yaml:** default profile = postgres (local), `ddl-auto: update`, springdoc swagger at `/swagger-ui.html`, port 8080; `h2` profile overrides datasource + `ddl-auto: create-drop`.

---

## 5. FRONTEND CONVENTIONS

**Structure** (`src/`):
```
api/            http.ts (axios instance, baseURL=http://localhost:8080/api/v1), <entity>.ts
types/          api.ts (ApiResponse<T>, PageResponse<T>), <entity>.ts
stores/         <entity>.ts (pinia: state, loading, error, actions)
router/         index.ts
views/          <Entity>ListView.vue, <Entity>FormView.vue, DashboardView.vue
components/      ui/ (shadcn-vue), data-table/DataTable.vue, AppShell.vue, StatusBadge.vue, EmptyState.vue
lib/            utils.ts (cn helper from shadcn)
```
**Component foundation:** **Every component defaults to shadcn-vue as its base** (Button, Input, Select, Dialog, Table primitives, Card, Badge, DropdownMenu, Sonner/Toast base, etc.). Only hand-roll a component when shadcn-vue has no equivalent — and say so. Add components with `npx shadcn-vue@latest add <name>`.

**Patterns:**
- One axios instance with `baseURL`, interceptors that unwrap `ApiResponse` and normalize errors (surface `message` + `errors[]`). All API calls go through `api/`.
- Pinia store per entity owns the page data + query state (`page`, `size`, `sort`, `search`, filters), `loading`, `error`, and async actions; views stay thin.
- **Every list has three states:** loading (skeleton/spinner), empty (`EmptyState` with a CTA), error (message + retry). Never show a blank screen.
- Forms: disable submit while pending, show field errors from the backend 400 `errors[]`, toast on success.
- Responsive first (it's a PWA): mobile-friendly layout, `flex`/`grid` with Tailwind breakpoints. Test at mobile width.
- **App shell** (`AppShell.vue`, already scaffolded): responsive chrome — a **collapsible left sidebar + top bar on `md+`**, swapped for a **native-style fixed bottom navigation on mobile**. Both read the same list from `config/nav.ts`; page content renders in the default slot. Responsiveness is non-negotiable — verify both breakpoints.
- **Nav & layout hygiene** (common polish misses): `config/nav.ts` holds **destinations only** — a "New X" / "Create" is an **action button on the list page**, not its own nav entry (don't duplicate the list and its create action in the sidebar). And **don't leave large empty side gutters** on desktop: size the content container to the viewport with sensible padding (e.g. `max-w-7xl` or full-width), not a narrow column that wastes most of the screen. Defer to the `senior-frontend-engineer` skill for these calls.

### Reusable `DataTable` component (CRITICAL — build during scaffolding, domain-agnostic)
A single generic, reusable table used for **every** list in the app. Server-driven to match the backend `PageResponse` contract. Lives at `components/data-table/DataTable.vue`.

**Required props:**
- `columns: Column[]` — each `{ key, header, type?, sortable?, filterable?, formatter?, align?, width? }`.
- `type ∈ 'text' | 'number' | 'date' | 'datetime' | 'currency' | 'badge' | 'boolean' | 'actions'` — drives cell rendering (e.g. `date`→localized, `badge`→`StatusBadge`, `currency`→formatted).
- `rows: T[]` — the current page's `content`.
- `loading: boolean`, and the server page meta: `page`, `size`, `totalElements`, `totalPages`.

**Required features (all present, not optional):**
- **Search input** (debounced ~300ms) → emits `update:search`.
- **Pagination at the bottom** — page size selector, prev/next, "X–Y of N" → emits `update:page` / `update:size`.
- **Sorting** — click sortable headers to cycle asc/desc → emits `update:sort` as `"field,dir"`.
- **Custom filter dropdowns** — a `filters` slot/prop so each usage injects contextual dropdowns (e.g. a **status** dropdown). Shape: `filterConfig: { key, label, options: {label,value}[] }[]` → emits `update:filters`. Must support a status filter out of the box.
- The parent (store) owns query state; the table is **controlled** and emits changes — it does NOT fetch. This keeps it reusable and server-paginated.

**Optional, boolean-toggled features (add these, default off unless noted):**
- `selectable` (row checkboxes + `update:selected`), `showRowActions` (edit/delete/view action column via `actions` slot), `showIndex` (row number column), `striped` (default on), `stickyHeader`, `emptyText`, `exportable` (CSV of current page), `refreshable` (refresh button → `refresh` event), `dense`.

Build it generic and dumb (props in, events out) so it drops into any entity's list view unchanged. Style it with the APA design system (§6).

### Toast notifications (MANDATORY — build during scaffolding)
A global toast system. Pattern mirrors the ReconMaster app (`C:\Users\X1 Carbon\Documents\EMTECH PROJECTS\ReconMaster\fam-recon-master-frontend` — `app-toast.component.ts` + `styles.scss` keyframes). Implement in Vue as a **Pinia `toast` store** + a single teleported **`ToastHost.vue`** container rendering the stack; call via `const toast = useToast(); toast.success('Saved')`.

- **Position:** fixed **top-right** of the viewport.
- **Enter:** slide **downwards** into place + fade in — `from { opacity:0; transform:translateY(-1.5rem) } to { opacity:1; transform:translateY(0) }`, ~**700ms** `cubic-bezier(0.16, 1, 0.3, 1)` (gentle).
- **Leave:** slide out **to the right** — `from { transform:translateX(0) } to { transform:translateX(115%) }`, ~**400ms** `cubic-bezier(0.4, 0, 1, 1)` (snappier). Keep opacity during the slide so it reads as "flying off to the right".
- **Stacking:** multiple toasts stack as a **vertical list** with **newest at the TOP** (older ones pushed down). Keep the store oldest-first for FIFO logic but render the list reversed. Use Vue `<TransitionGroup>` so siblings animate their position smoothly when one leaves.
- **Order:** auto-dismiss **FIFO** — the oldest toast (now at the **bottom** of the stack) leaves first, so they exit in arrival order from the bottom up. Defer DOM removal until the leave animation finishes so the exit always plays.
- **Types:** `success | error | warning | info`, each with an icon + a 10%-tint background of the type colour and a full-colour border/text (success→green, error→APA accent red `#bd1e0f`, warning→amber, info→APA primary `#19345f`). Default durations: success ~2s, info ~4s, warning ~5s, error ~3s. Compact rounded card, subtle shadow, dismissible.
- Build on the shadcn-vue toast/sonner primitive where it helps, but the position/animation/stacking rules above are the spec.

**PWA:** configure `vite-plugin-pwa` with `registerType:'autoUpdate'`, a `manifest` (name, short_name, theme_color `#19345f`, background_color, icons 192/512, `display:'standalone'`). Verify the manifest loads (DevTools → Application).

---

## 6. DESIGN SYSTEM — APA INSURANCE

### Typography
Font stack (THIS EXACT ORDER, everywhere — set as the default sans):
```
"Trebuchet MS", "Lucida Sans Unicode", "Lucida Grande", "Lucida Sans", Arial, sans-serif
```

### Brand colors
- **Primary (navy blue):** `#19345f`  — headers, primary buttons, nav, key text.
- **Accent (red):** `#bd1e0f` — destructive actions, important highlights, active/alert. Use sparingly.
- Neutrals: Tailwind `slate` scale for text/borders/backgrounds.

**Primary (navy) scale:**
```
50:#f0f4f9 100:#dbe4f0 200:#b8c9e0 300:#8ba7cc 400:#577fae
500:#345f8c 600:#24476e 700:#19345f 800:#122744 900:#0c1a2e   DEFAULT:#19345f
```
**Accent (red) scale:**
```
50:#fdf0ef 100:#fad9d5 200:#f4b3ac 300:#ed8379 400:#e3523f
500:#d6321f 600:#bd1e0f 700:#9c180c 800:#7a130a 900:#5c0f08   DEFAULT:#bd1e0f
```

### Tailwind v4 config is CSS-first — put tokens in `src/assets/index.css`
No `tailwind.config.js`. Declare the font + brand scales in an `@theme` block (exposes `font-sans`, `bg-primary-700`, `text-accent-600`, etc.):
```css
@import "tailwindcss";

@theme {
  --font-sans: "Trebuchet MS", "Lucida Sans Unicode", "Lucida Grande", "Lucida Sans", Arial, sans-serif;

  --color-primary-50:#f0f4f9; --color-primary-100:#dbe4f0; --color-primary-200:#b8c9e0;
  --color-primary-300:#8ba7cc; --color-primary-400:#577fae; --color-primary-500:#345f8c;
  --color-primary-600:#24476e; --color-primary-700:#19345f; --color-primary-800:#122744; --color-primary-900:#0c1a2e;

  --color-accent-50:#fdf0ef; --color-accent-100:#fad9d5; --color-accent-200:#f4b3ac;
  --color-accent-300:#ed8379; --color-accent-400:#e3523f; --color-accent-500:#d6321f;
  --color-accent-600:#bd1e0f; --color-accent-700:#9c180c; --color-accent-800:#7a130a; --color-accent-900:#5c0f08;
}
```
**shadcn-vue tokens** (its `init` writes a `:root`/`.dark` block using OKLCH + an `@theme inline` map). After init, override the brand-driven ones so shadcn primitives use APA colours:
```css
:root {
  --primary: #19345f;            --primary-foreground: #ffffff;
  --destructive: #bd1e0f;        /* APA red onto destructive */
  --ring: #19345f;
  --radius: 0.5rem;
}
```
**Font gotcha:** `shadcn-vue init` writes its own `@theme inline { --font-sans: 'Geist…' }`. Define `--font-sans` (the Trebuchet stack) ONLY in the regular `@theme` block and REMOVE/avoid it in `@theme inline` — declaring the same token `inline` stops it being emitted to `:root`, so `font-family: var(--font-sans)` silently resolves to nothing. Also set the literal Trebuchet stack on `html, body` as the authoritative global default, and drop the Geist web-font `@import` the CLI adds.

Set the PWA `theme_color` and the top app bar to `#19345f`. Primary buttons = primary; delete/alert = accent/destructive red. Clean and corporate — generous whitespace, one accent colour, no gradients.

---

## 7. INFRASTRUCTURE & COMMANDS

**Postgres (local, already installed):** create the DB once, then point `application.yaml` at it.
```sql
-- psql: create the assessment database (name per APP_NAME, e.g. apa_claims)
CREATE DATABASE <APP_DB>;
```
`application.yaml` (default/postgres profile): `jdbc:postgresql://localhost:5432/<APP_DB>`, local `username`/`password` (default local install is usually `postgres`/`postgres` — confirm with the human if auth fails).

**Commands:**
```bash
# Backend (from backend/)
mvn spring-boot:run                                   # postgres (default)
mvn spring-boot:run -Dspring-boot.run.profiles=h2     # FALLBACK if Postgres blocks
# → Swagger: http://localhost:8080/swagger-ui.html    Actuator: /actuator/health

# Frontend (from frontend/)
npm install
npm run dev                                           # http://localhost:5173
```

**Logo / favicon:** use the **'APA Insurance Favicon Set'** folder. If it isn't already in the project, copy it from the Downloads folder (`C:\Users\X1 Carbon\Downloads\`) into `frontend/public/` and wire the favicon + PWA icons (192/512) from it. Use the APA logo in the app shell header.

---

## 8. VERIFICATION CHECKLIST (run before declaring Phase 1 done)

**Backend (Swagger or curl):**
- [ ] Each endpoint returns the right status code.
- [ ] POST with valid body → 201 + resource.
- [ ] POST with invalid body → 400 + field errors (test a missing required field).
- [ ] GET missing id → 404.
- [ ] GET list returns `PageResponse` and honors `page`/`size`/`sort`/`search`/filters (test each).
- [ ] Seed data is present on a fresh start (enough rows to show >1 page).

**Frontend (browser):**
- [ ] List renders seed data through the `DataTable`; search, sort, pagination, and the status filter all work against the server.
- [ ] Loading + empty + error states all reachable.
- [ ] Create form writes to backend and the list updates.
- [ ] Validation error from backend shows under the field.
- [ ] No console errors; responsive at mobile width; PWA manifest loads.

**End-to-end:** create → see in list → edit/update status → (delete) — all persist across refresh.

---

## 9. GIT WORKFLOW — MONOREPO, COMMIT ONLY, NEVER PUSH

**One repo holds BOTH apps** (monorepo):
```
<repo-root>/
  backend/     Spring Boot
  frontend/    Vue PWA
  README.md
  CLAUDE.md
  .gitignore   (covers target/, node_modules/, dist/, .env, *.log)
```

**Repo setup is HUMAN-GATED.** On assessment day, in order:
1. Human reads the project details, then runs `gh auth login` themselves.
2. Human explicitly tells the agent to set up the repo.
3. **Only then** the agent: initializes the repo at `<repo-root>` (`git init`), copies the starter templates (`backend/`, `frontend/`) in, adds `.gitignore` + README, and makes the first commit.
4. Commit after each green milestone:
   `scaffold` → `backend CRUD + swagger` → `frontend list+form+toasts wired` → `validation + branding` → `README + AI note`.
   ```bash
   git add -A && git commit -m "<milestone>"
   git checkout -b feature/<standout>   # Phase 2: implement, verify, commit
   ```

**The agent NEVER runs `git push`, `gh repo create`, or any remote/publish command — the human publishes.** Commit freely; push never.
**BANNED: one giant end-of-build commit.** Each milestone above is its own commit — the history is evidence of a controlled, deliberate process (which the panel grades). If you reach the end with everything uncommitted, stage it in logical milestone-sized commits, not a single `Everything` blob.
**main must always be working.** Keep Phase 2 on main only if green; otherwise leave it on its branch.

---

## 10. AI-ASSISTED DEVELOPMENT (explicit assessment task)

The third task is to show AI-assisted development. You ARE doing it (Claude Code + this manual). Make it visible:
- Keep this `CLAUDE.md` in the repo — it demonstrates a deliberate, documented AI workflow.
- Add a **"AI-Assisted Development"** section to the README (§11 item 8): which tool (Claude Code / Opus), how it was used (scaffolding, implementing the vertical slice, validation, the Phase-2 feature), and how you steered/verified it.
- **Name your control instruments:** this `CLAUDE.md` as the operating manual; the **skills** you loaded (`senior-frontend-engineer` for UI, others as needed); running **`/code-review`** on the diff before finishing; and **milestone commits** as the audit trail.
- Mention one concrete example of reviewing/correcting AI output — assessors want to see you *driving*, not just accepting.

---

## 11. README.md (write during the polish window — assessors read this first)

Root `README.md`, in this logical order:
1. **App overview** — name + 2–3 sentences on what the system does and who it's for.
2. **Tech stack** — two compact tables, **Frontend** and **Backend**, listing the key tech + version (Vue 3, Vite, TypeScript, Tailwind v3, shadcn-vue, Pinia, vue-router, vite-plugin-pwa / Java 21, Spring Boot 4.2.x, Spring Data JPA, PostgreSQL, springdoc-openapi).
3. **Prerequisites** — Java 21, Node 20+, PostgreSQL running locally, the DB created.
4. **Getting started / run** — exact copy-paste steps that work **out of the box**:
   - Backend: create DB, set credentials in `application.yaml`, `mvn spring-boot:run` (+ the `h2` fallback one-liner). Note the runnable build output (`mvn clean package` → `backend/target/*.jar`, run with `java -jar`).
   - Frontend: `npm install`, `npm run dev`; production build `npm run build` → `frontend/dist/` (served as a PWA), preview with `npm run preview`.
   - **Installing the PWA on another device** (document this): PWA install needs a *secure context* — HTTPS or `localhost`. `npm run dev` disables the service worker, and a phone hitting `http://<LAN-IP>:4173` is **not** secure, so it won't install. Expose the running `npm run preview` over a trusted HTTPS tunnel with **cloudflared**:
     ```bash
     # install cloudflared
     #   Windows:  winget install --id Cloudflare.cloudflared
     #   macOS:    brew install cloudflared
     #   Linux:    brew install cloudflared   (or download the binary from Cloudflare's GitHub releases)
     # then, with `npm run preview` running on 4173:
     cloudflared tunnel --url http://localhost:4173
     ```
     Open the printed `https://*.trycloudflare.com` URL on the device → Chrome ⋮ → *Install app*.
     **Avoid ngrok's free tier for this:** its browser-warning interstitial is returned in place of `/manifest.webmanifest` and `/sw.js`, so the browser receives HTML where it expects JSON/JS — the manifest fails to parse and the service worker won't register, so install is blocked. cloudflared quick tunnels have no interstitial. (Also set Vite `preview.allowedHosts: true` so the tunnel host isn't rejected.)
5. **Login credentials** — ONLY if the app has auth: list seeded username/password(s) and roles. (Omit this section entirely if no auth.)
6. **Key dependencies** — short annotated list explaining the notable ones and why: PostgreSQL (persistence), Spring Data JPA (ORM), springdoc (API docs), shadcn-vue (UI components), Pinia (state), vite-plugin-pwa (installable PWA).
7. **API documentation** — Swagger UI link `http://localhost:8080/swagger-ui.html`.
8. **AI-assisted development — how the agent was steered & verified** (this is an explicitly graded task — do not skip it). Cover: the tool (Claude Code / Opus); the **control instruments** — the committed `CLAUDE.md` operating manual, the **skills** loaded (e.g. `senior-frontend-engineer` for UI), running **`/code-review`** on the diff, and **milestone commits**; and **one concrete example** of catching/correcting agent output (what it got wrong, how you steered it). Show you were *driving*, not rubber-stamping.
9. **Project structure** — brief `backend/` + `frontend/` tree.

Keep it scannable (headings, tables, fenced commands). It should let a stranger clone and run both apps in under 5 minutes.

---

## 12. CONDITIONAL DEPENDENCIES — add ONLY if the prompt requires it

| Need                | Backend                                                                 | Frontend |
|---------------------|-------------------------------------------------------------------------|----------|
| Auth / login / JWT  | `spring-boot-starter-security`, `io.jsonwebtoken:jjwt-api/impl/jackson:0.12.x`; SecurityConfig (stateless), JWT filter, `/api/auth/login` | pinia auth store, axios Authorization interceptor, route guards, login view |
| File upload         | `MultipartFile` endpoint, store path/bytes                              | file input + `multipart/form-data` |
| Email               | `spring-boot-starter-mail`                                              | — |
| Scheduling          | `@EnableScheduling` + `@Scheduled`                                      | — |
| Mapping boilerplate | MapStruct (`org.mapstruct`) — only if many DTOs                         | — |
| Caching             | `spring-boot-starter-cache` + `@Cacheable`                             | — |
| Charts (dashboard)  | aggregate endpoint returning counts                                    | `chart.js` + `vue-chartjs` |

Keep the dependency set minimal. Every extra dependency is a potential 3-minute rabbit hole you don't have.
