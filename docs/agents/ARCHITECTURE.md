# Architecture — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
No code yet. Planned: one Spring Boot service that imports the Apă-Canal Sibiu bulletins
into PostgreSQL and serves the React app and its API (D-001, D-002, D-004). The first
structural plan fills this page.

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|

## Data flow
None yet.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|

## Configuration
| Name | Where set | Used by | Notes |
|---|---|---|---|
<!-- names only, never values -->

## Build, deploy, runtime
Planned: Maven builds one jar with the frontend inside; GitHub Actions builds the image,
publishes it to ghcr.io and deploys it to an Azure VM behind Caddy on every merge to
`main` (D-001, D-003; details Q-007). See AGENTS.md sections 2 and 5.

## Boundaries
None yet.
