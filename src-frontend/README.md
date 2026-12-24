# iMonitor Dashboard (v2)

React admin dashboard for community monitoring, case management, analytics, and program configuration. Built with [Create React App](https://create-react-app.dev/) 3.x.

Configuration is loaded at **build time** from environment variables (`REACT_APP_*`). See [`.env.example`](.env.example) for the full list.

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|--------|
| **Node.js** | **14.x LTS** (recommended: `14.21.3`) | `react-scripts@3.4.3` and `node-sass@4.x` are tested on Node 10–14. Node 16+ often fails on `node-sass` unless you upgrade tooling. |
| **npm** | **6.x** (with Node 14) or **8+** | Use the npm bundled with your Node install, or align with your CI image. |
| **Backend API** | — | A compatible REST API v1.0 service (same AES passphrase as below). |
| **Google Maps** | — | Maps JavaScript API key with Maps SDK enabled (if using map features). |

Optional: **Firebase** (chat / RTDB), **MongoDB Charts**, **Twilio WhatsApp**, **Cloudinary** (usually configured per community via the API after login).

---

## Core dependency versions

Versions below are from [`package.json`](package.json) (`package-lock.json` may resolve slightly newer patch releases).

| Package | Version |
|---------|---------|
| `react` | ^16.13.1 |
| `react-dom` | ^16.13.1 |
| `react-scripts` | 3.4.3 |
| `react-router-dom` | ^5.2.0 |
| `redux` | ^4.0.5 |
| `react-redux` | ^7.2.1 |
| `axios` | ^0.27.2 |
| `firebase` | ^7.24.0 |
| `antd` | ^4.18.5 |
| `bootstrap` | ^4.5.2 |
| `react-bootstrap` | ^1.3.0 |
| `node-sass` | ^4.9.4 |
| `highcharts` | ^8.2.0 |
| `leaflet` | ^1.7.1 |
| `react-leaflet` | 3.1.0 |
| `i18next` / `react-i18next` | ^19.7.0 / ^11.7.2 |
| `@mongodb-js/charts-embed-dom` | ^2.1.0 |

App version: **0.1.0** (`imonitornextgen`).

---

## Quick start

### 1. Clone and install

```bash
git clone <your-repo-url>
cd imonitor-dashboard-v2
npm install
```

### 2. Environment file

```bash
cp .env.example .env
```

Edit `.env` and set at least the **required** variables in the next section.  
**Do not commit `.env`** (it is listed in `.gitignore`).

### 3. Run locally

```bash
npm start
```

Open [http://localhost:3000](http://localhost:3000). The dev server reloads on file changes.

### 4. Production build

```bash
npm run build
```

Output is written to `build/`. Serve that folder with any static host (nginx, S3, etc.).

The build script raises the Node heap limit (`--max_old_space_size=4096`) because the bundle is large.

### Node 14 on the server (already installed)

Node from Debian's apt repo is v20, which breaks `node-sass@4`. Node **14.21.3** is installed from NodeSource on `sby-dual13`:

```bash
node -v    # v14.21.3
npm -v     # 6.14.18
```

If it ever needs reinstalling:

```bash
curl -fsSL https://deb.nodesource.com/setup_14.x | bash -
apt-get install -y nodejs
```

> Node 14 is EOL (no security patches). Fine for offline **builds**; do not expose it as a public runtime. Moving to Node 18/20 requires migrating `react-scripts` + `node-sass` → `sass` (separate effort).

### Verify the toolchain with a real build

```bash
npm ci          # or npm install if package-lock drift
npm run build
ls -lh build/
```

A populated `build/` (with `index.html` + `static/js/*.js`) proves the tooling works. Only after that should you sync `build/` to `/home/duretech/public_html/dashboardv2`.

---

## Configuration (`.env`)

| Variable | Required | Description |
|----------|----------|-------------|
| `REACT_APP_API_URL` | **Yes** | Backend base URL **with trailing slash**, e.g. `https://api.example.com/service/v1.0/` |
| `REACT_APP_BASE_URL` | **Yes** | Public dashboard origin, e.g. `https://dashboard.example.com` (used for connectivity checks) |
| `REACT_APP_AES_PASSPHRASE` | **Yes** | Must **exactly match** the backend passphrase used for request payload encryption (`_dlt` / `_drp`) |
| `REACT_APP_GOOGLE_MAPS_API_KEY` | **Yes** if maps are used | Google Maps JavaScript API key |
| `REACT_APP_FEEDBACK_URL` | No | Full URL for external feedback/issue form (encryption skipped for this URL only) |
| `REACT_APP_FIREBASE_DISCUSSION_BOARD_URL` | No | Legacy Firebase RTDB base URL for discussion board |
| `REACT_APP_MOBILE_APP_URL` | No | Link inserted into WhatsApp message templates |
| `REACT_APP_STREET_VIEW_BASE_URL` | No | Base URL for street-view helper pages (Inbox / Maps) |
| `REACT_APP_REPORTS_BASE_URL` | No | Base URL for static PDF reports on the program dashboard |
| `REACT_APP_MONGODB_CHARTS_BASE_URL` | No | MongoDB Charts embed base, e.g. `https://charts.mongodb.com/charts-<project-id>` |
| `REACT_APP_TWILIO_ACCOUNT_SID` | No | Twilio Account SID (WhatsApp from browser; prefer backend in production) |
| `REACT_APP_TWILIO_AUTH_TOKEN` | No | Twilio auth token |
| `REACT_APP_TWILIO_WHATSAPP_FROM` | No | E.g. `whatsapp:+1234567890` |
| `REACT_APP_WHATSAPP_BRAND_LINE` | No | Signature line in WhatsApp bodies |
| `REACT_APP_NETWORK_CHECK_URL` | No | Override URL for offline detection (default: `REACT_APP_BASE_URL/favicon.ico`) |

Runtime wiring lives in [`src/config/runtime.js`](src/config/runtime.js). API path constants are in [`src/services/urls.js`](src/services/urls.js).

### Firebase after login

Firebase project settings (apiKey, databaseURL, etc.) are fetched from your backend on login and stored locally—not from `.env`. Empty fallbacks are in [`src/services/firebase.js`](src/services/firebase.js).

### MongoDB Charts

Set `REACT_APP_MONGODB_CHARTS_BASE_URL`, then update chart IDs in [`src/views/MongoDBCharts/ChartConfig.js`](src/views/MongoDBCharts/ChartConfig.js) for your Charts project.

### Deploy path (`homepage` / `PUBLIC_URL`)

In [`package.json`](package.json), `homepage` controls the app subpath:

- `"."` — served from domain root (`/`).
- `"https://example.com/myapp"` or `"/myapp"` — assets and router use that basename.

[`src/App.js`](src/App.js) uses `PUBLIC_URL` (derived from `homepage` at build time) for `BrowserRouter` `basename`.

---

## npm scripts

| Command | Description |
|---------|-------------|
| `npm start` | Development server on port 3000 |
| `npm run build` | Optimized production build → `build/` |
| `npm test` | Jest tests (CRA interactive mode) |
| `npm run eject` | **Irreversible** — ejects CRA config (avoid unless necessary) |

---

## Troubleshooting

**`node-sass` / Python / Node version errors**  
Use Node **14.x**, or plan an upgrade to `sass` (`dart-sass`) and newer `react-scripts` in a separate effort.

**Build runs out of memory**  
The project already increases the heap for `npm run build`. On small CI runners, allocate more memory or build locally.

**API calls fail / garbled payloads**  
Confirm `REACT_APP_API_URL` and `REACT_APP_AES_PASSPHRASE` match the backend.

**Maps do not load**  
Set `REACT_APP_GOOGLE_MAPS_API_KEY` and restrict the key by HTTP referrer in Google Cloud Console.

**Blank Charts section**  
Set `REACT_APP_MONGODB_CHARTS_BASE_URL` and valid chart IDs in `ChartConfig.js`.

---

## Security notes

- Never commit `.env` or real API keys to git.
- Rotate any credentials that were previously hardcoded in source or old git history.
- Prefer sending WhatsApp/SMS from your **backend** instead of exposing Twilio tokens in the browser.

---

## Project layout (high level)

| Path | Purpose |
|------|---------|
| `src/config/runtime.js` | Environment-driven URLs and feature flags |
| `src/services/` | API client, encryption, Firebase, URL constants |
| `src/views/` | Feature screens (Dashboard, Inbox, Smart setup, etc.) |
| `src/routes/` | Route definitions |
| `public/` | Static assets and `index.html` |

---

## Learn more

- [Create React App documentation](https://create-react-app.dev/docs/getting-started)
- [React 16 documentation](https://16.reactjs.org/)