# APA Digital Factory — Practical Assessment (Mock #2)

**Role:** Full Stack Software Engineer (Senior)
**Time budget:** 40 minutes build (self-timed). Submission = source in a git repo.
**Stack:** Spring Boot backend API + Vue PWA frontend + AI-assisted development.

---

## Scenario

APA's **Medical line** needs a lightweight service to manage **pre-authorization
requests**. Before a hospital performs a planned procedure for an insured member,
the provider submits a pre-authorization. An assessor reviews it and either
approves an amount or declines it. Approvals must never let a member exceed their
**annual benefit limit**, and an approved pre-auth consumes part of that limit.

Build the **Member Benefit Pre-Authorization Service**.

---

## Entities

### Member  *(supporting entity — seed data + GET/list only; no create/update UI required)*
- `memberNumber` — auto, unique, format `MBR-NNNNN`
- `fullName`
- `scheme` — enum { `INDIVIDUAL`, `CORPORATE`, `SME` }
- `annualBenefitLimit` — KES, > 0
- `benefitUsed` — KES, maintained by the system (starts 0), never exceeds the limit
- `status` — enum { `ACTIVE`, `SUSPENDED`, `LAPSED` }
- audit timestamps

Derived/readable: **remaining benefit = `annualBenefitLimit − benefitUsed`**.

### PreAuthorization  *(primary entity — full lifecycle)*
- `preAuthRef` — auto, unique, format `PA-YYYY-NNNNN`
- `member` — FK, **required**; a pre-auth may only be created for an **ACTIVE** member
- `providerName` — required (the hospital/clinic)
- `procedureCode` — required
- `procedureDescription` — required, ≥ 10 chars
- `diagnosis` — required
- `requestedAmount` — KES, > 0
- `requestDate` — required, **not in the future**
- `status` — enum { `PENDING`, `APPROVED`, `DECLINED`, `CANCELLED`, `UTILISED` }, default `PENDING`
- `approvedAmount` — required when `APPROVED`; must satisfy `0 < approvedAmount ≤ requestedAmount`
  **and** `approvedAmount ≤ member's remaining benefit` at approval time
- `declineReason` — required when `DECLINED`, ≥ 10 chars
- audit timestamps

---

## Lifecycle (enforce server-side)

```
PENDING  → APPROVED    (needs valid approvedAmount AND it fits remaining benefit;
                        on approval, add approvedAmount to member.benefitUsed)
PENDING  → DECLINED    (needs declineReason)
PENDING  → CANCELLED
APPROVED → UTILISED     (procedure went ahead; benefit stays consumed)
APPROVED → CANCELLED    (reverses the approval: subtract approvedAmount back from
                         member.benefitUsed)
DECLINED, UTILISED, and CANCELLED are terminal.
```

- Illegal transitions → error (distinct from a plain validation error).
- The benefit bookkeeping (consume on approve, restore on cancel-after-approve)
  must stay **consistent** — a member's `benefitUsed` should never drift or exceed
  the limit, even under repeated approve/cancel cycles.

---

## List endpoint (PreAuthorizations)

Server-side:
- **paginated**
- **search** — `preAuthRef`, `providerName`, member `fullName` or `memberNumber`
- **filter** — `status`, member `scheme`
- **sort** — `requestDate`, `requestedAmount`

---

## Frontend (Vue PWA)

- PreAuthorization **list** as a DataTable with the filters/search/sort above.
- **Create** form (pick an ACTIVE member; show that member's remaining benefit so the
  user understands the cap).
- **Detail / action** view: lifecycle-gated actions (Approve with amount, Decline with
  reason, Cancel, mark Utilised) — only legal actions shown per current status.
- Toasts on success/error; map server validation errors back to form fields.
- Responsive + installable PWA. Seed data (a handful of members across schemes with
  differing used/remaining, plus some pre-auths in various states).

---

## What's graded (senior bar)

1. **Working software end-to-end** (FE+BE) with meaningful validation.
2. **Implementation quality** — Jira conventions (`BaseEntity`, `ApiResponse<T>` envelope,
   `GlobalExceptionHandler`, `/api/v1/<plural>`), the mandated list pagination/search/
   filter/sort, responsiveness, lifecycle + **cross-entity benefit rules** enforced
   server-side and kept consistent.
3. **Key decisions vs tradeoffs** — what you cut/prioritized and why.
4. **Agentic control & quality (weighted heavily)** — decompose & direct vs rubber-stamp,
   catch/correct agent mistakes, verify claims, disciplined scope (Phase 1 before Phase 2,
   ask-when-unsure, commit-never-push, milestone commits, README + AI-assisted write-up).
5. Score + scorecard + band-up advice.

**Phase-2 optional standout (pick ONE, only if Phase 1 is solid & time remains):**
benefit-utilisation dashboard · members-near-limit alert list · CSV export · offline-first slice.

---

## Rules
- Follow `apa-assessment/CLAUDE.md`.
- **Commit per milestone; NEVER push.**
- When scope is ambiguous (core vs additive), **ask** — don't guess.
- Self-time to **40 minutes**. Note your elapsed time; come back and say **"done"** for evaluation.
