# real-estate-erp

Enterprise resource planning starter for real estate operations.

## Stack

- **API**: Node.js + Express (`api/`) — port 3001
- **Web**: React + Vite (`web/`) — port 5173

## Development

```bash
npm install
npm run dev
```

Open http://localhost:5173 for the property management UI. The Vite dev server proxies `/api` requests to the Express API.

### Run services individually

```bash
npm run dev:api   # API only
npm run dev:web   # Web only
```

## API endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/health` | Health check |
| GET | `/api/properties` | List properties |
| POST | `/api/properties` | Create a property |
