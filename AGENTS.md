# AGENTS.md — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
## How we work here

**Before any work:** `git fetch --all --prune`, then `git pull --ff-only`. Stop on a
non-fast-forward or on uncommitted changes you did not make.

**Always load** (indexes; open the entry, or its topic file, before you rely on it):
`docs/agents/DECISIONS.md`, `docs/agents/PATTERNS.md`,
`docs/agents/CONTRACTS.md`, `docs/agents/OPEN-QUESTIONS.md`, `CONTEXT.md`.

**Load on demand:**

| When | Load |
|---|---|
| You rely on an entry | the entry, or its topic file under `docs/agents/<kind>/` |
| Structural work | `docs/agents/ARCHITECTURE.md` |
| Old code or a past decision needs explaining | `docs/agents/DECISIONS-SUPERSEDED.md`, `PATTERNS-SUPERSEDED.md` (never obeyed) |
| UI work | `docs/design/DESIGN.md`, `docs/design/registry.yaml` |

**Flow:** a change to more than a few lines, or one with a design choice, starts with
`/plan`. The approved plan runs with `/build`. Small fixes go straight to build, with
tests first where tests exist.

### The gate
Ask yourself: **does this change something already approved?**
- **Do, then report:** add a `candidate` pattern; add or answer an open question
  (only with an answer the user gave); write a `Proposed answer` the evidence
  supports (the question stays `investigating` until the user confirms it); fix a
  typo, link or moved path; code that follows the approved entries.
- **Propose and wait:** change, supersede or delete an `approved` pattern or
  decision; promote `candidate → approved`; add a decision; code that contradicts an
  entry. Use this shape, then stop:

```text
PROPOSAL: <add-decision | change | supersede | promote | delete>
- Existing: <ID and what it says, or "none">
- Proposed: <the new rule>
- Why now: <what changed>
- Impact: <files that follow the old rule>
- If approved: <old ID> → superseded-by <new ID> (kept, not deleted)
```
Before you propose, check `docs/agents/REJECTED.md`: never re-propose a rejected item
without new evidence. A rejected proposal is added there with the reason.

### Hard rules
- Build only from `approved` entries. Unanswered means out of scope: record a Q-,
  never invent a value, a requirement or a behaviour.
- Add nothing nobody asked for. Note it as a suggestion instead.
- Build the smallest change that meets the approved criteria, reusing existing code.
  A new abstraction, dependency, configuration option, extension point or broad
  refactor needs a concrete reason today. Never at the cost of tests or error handling.
- Tests first where the repo has tests. Never change what an existing test asserts
  to make code pass; an assertion you think is wrong goes to the user.
- Never write a secret, token, password or personal data into a file, commit or log.
- Never push, tag, release, or deploy without the user's go for that action.
- When you cite past work, label the intent: **replicate** (only for an `approved`
  pattern) or **for awareness only**. History is not a template.
- The code wins over any document. When they disagree, say so and fix the document.
- Report honestly: a failed check is reported with its output; a skipped step is
  named with its reason.

### Ledger rules
- IDs are one sequence per kind in this repo: `D-`, `PATTERN-`, `C-`, `Q-`. Never renumber.
- A provided contract (C-) lives here only; consumers link to it. Changing one is a
  PROPOSAL, and the plan names the consumer files too.
- Superseded entries stay (`status: superseded-by <ID>`) so old code stays explainable.
  Their index lines live in `DECISIONS-SUPERSEDED.md` / `PATTERNS-SUPERSEDED.md`, not
  in the always-loaded indexes; the lint (`--fix`) moves them.
- After any ledger change: `python3 docs/agents/tools/ledger-lint.py --fix` (next free
  ID: `--next D`). It must pass.
- **Confirmed:** when the user confirms an entry in a plan, set `- **Confirmed:** <date>`
  on it. Any edit to an entry removes its Confirmed line.
- A new reusable practice becomes a `candidate` pattern in the same session.
- A settled constraint becomes a decision PROPOSAL in the same session.
<!-- graffino-agentic:end -->

## 1. What this repo is
A web app for drinking-water quality by locality in Sibiu county, with email alerts
(project P63; scope in `README.md`, answer in Q-001). Data comes only from the public
bulletins of Apă-Canal Sibiu (D-002, C-001). The scaffold is built (login, session, rate
limit, test accounts, OpenAPI, the home and login screens); the bulletin import is not.

## 2. Stack and commands
Java 21 + Spring Boot 4.1 (Maven), PostgreSQL 16 + Flyway, React + TypeScript (Vite, npm)
in `frontend/`, one service; Docker Compose locally; JUnit + Testcontainers; CI on
GitHub Actions (D-008).

Every command below was run on 2026-12-28 (Windows, Git Bash). First `cp .env.example .env`
and fill every value: the app refuses to start without them (D-007).

```bash
# install:    ./mvnw -B dependency:go-offline && npm ci --prefix frontend
# build:      ./mvnw -B package        # builds the frontend too; one jar in target/
# run:        docker compose up --build   # app on :8081 (APP_PORT, Q-017) + PostgreSQL 16 + Mailpit (:8025)
#   dev:      docker compose up -d db
#             set -a && . ./.env && set +a && SERVER_PORT="${APP_PORT:-8081}" ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
#             npm run dev --prefix frontend   # :5173, proxies /api to :8081 (APP_PORT)
#             # start Vite only after spring-boot:run is up: it runs `npm ci` and rewrites node_modules
# test:       ./mvnw -B verify         # JUnit + Testcontainers; needs Docker running
# lint/types: ./mvnw -B spotless:check
#             npm run lint --prefix frontend        # eslint .
#             npm run typecheck --prefix frontend   # tsc -b; noEmit is set in tsconfig.*.json
# audit:      npm audit --omit=dev --prefix frontend
#             docker run --rm -v "$PWD:/src" -w /src ghcr.io/google/osv-scanner-action:v2.7.1 \
#               --lockfile=pom.xml --lockfile=frontend/package-lock.json   # same image as CI
# ci:         .github/workflows/ci.yml runs all of the checks above on every push and PR
# screenshot: not set (Q-004)
```

## 3. Layout
- The Maven project at the root (`pom.xml`, `src/`), the React app in `frontend/` (D-008).
  Details: `docs/agents/ARCHITECTURE.md`.
- `.github/workflows/ci.yml` — CI, one job with every check.
- `docs/agents/` — the knowledge ledger and the people's guide (`README.md`).
- `docs/design/` — design guardrails, registry, mocks and screenshots.
- `.claude/` — the `/plan` and `/build` skills and their agents.

## 4. Rules for this repo
- On Windows, where `python3` opens the Microsoft Store, run the Python tools with `py -X utf8`
  (without `-X utf8` the lint crashes printing its result on a cp1250 console).
- On Windows, in PowerShell, run the Maven wrapper as `.\mvnw.cmd`.
- Nu faci commit dacă testele sau lint-ul pică. Decizi după codul de ieșire al comenzii de
  test sau de lint, niciodată după un `grep` sau `tail` pe output-ul ei (un pipeline întoarce
  codul ultimei comenzi). Commit-ul 9e013b8 a intrat roșu așa și rămâne în istoric ca exemplu.

## 5. Release
An Azure VM (Ubuntu, Spain Central) behind Caddy; GitHub Actions builds the image and
publishes it to ghcr.io; every merge to `main` deploys (D-003). Details: Q-007.
A merge to `main` is a deploy: no merge, push, tag, release or deploy without the
user's go.

## 6. Definition of done
- The test command passes (section 2).
- The build, lint/types and audit commands pass (section 2).
- Screenshots of every changed screen, light and dark, compared with `docs/design/DESIGN.md`.
- New practices recorded as candidate patterns; open points recorded as Q- entries.
