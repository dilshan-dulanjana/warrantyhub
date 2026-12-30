# WarrantyHub

A warranty-claim tracker (Spring Boot, React, PostgreSQL) with an automated path from pull request to container image.

```
Browser -> frontend (nginx, :8080) -> /api -> backend (Spring Boot, :8080) -> PostgreSQL
                                              health and metrics on :8081, not public
```

## Run it

Needs Docker.

1. Copy `.env.example` to `.env` and set `DB_PASSWORD`.
2. Run `docker compose up --build --wait`.
3. Open http://localhost:8088. If that port is taken, set `WEB_PORT` in `.env`.

`docker compose down` stops it. Adding `-v` also deletes the database.

## Pipeline

Every pull request runs the [CI workflow](.github/workflows/ci.yml):

| Stage | Fails when |
|---|---|
| Secret scan (Gitleaks) | a credential is anywhere in the Git history |
| Backend tests | a unit test, or an API test against real PostgreSQL, fails |
| Frontend checks | lint, types, tests or build fail |
| Image build and scan (Trivy) | an image has a fixable HIGH or CRITICAL vulnerability |

On `main`, the scanned images are pushed to GitHub Container Registry, tagged with the commit SHA.

## API

| Request | Purpose |
|---|---|
| `POST /api/claims` | Submit a claim |
| `GET /api/claims?status=IN_REVIEW` | Newest 100 claims, optionally by status |
| `PATCH /api/claims/{id}/status` | Move a claim on; an invalid move returns 409 |

`SUBMITTED -> IN_REVIEW -> APPROVED or REJECTED -> CLOSED`

## Known limits

- **No login.** Anyone who can reach the app can read and change claims, so do not expose it to the internet or enter real customer data yet.
- No AWS deployment yet.
