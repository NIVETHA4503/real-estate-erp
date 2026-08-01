# AGENTS.md

## Project overview

Real Estate ERP — a monorepo with an Express API (`api/`) and a React + Vite frontend (`web/`). Property data is stored in memory for local development.

## Cursor Cloud specific instructions

### Services

| Service | Command | Port | Notes |
|---------|---------|------|-------|
| API | `npm run dev:api` | 3001 | Express; in-memory property store |
| Web | `npm run dev:web` | 5173 | Vite dev server; proxies `/api` to 3001 |
| Both | `npm run dev` | 3001 + 5173 | Uses `concurrently` |

### Setup

```bash
npm install
```

This installs root, `api`, and `web` workspace dependencies via npm workspaces.

### Lint / test / build

No lint or test scripts are configured yet. To build the frontend:

```bash
npm run build -w web
```

### Common gotchas

- Start the API before testing API-only endpoints. The web app expects the API on port 3001.
- Property data resets when the API process restarts (in-memory store).
- Use `npm run dev` from the repo root to run both services together.
