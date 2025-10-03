# Service App Frontend

React-based operator console for the customer service AI assistant.

## Getting Started

1. Install dependencies:
   ```bash
   npm install
   ```
2. Start the dev server (defaults to http://localhost:5173):
   ```bash
   npm run dev
   ```
3. Ensure the Spring Boot backend runs on http://localhost:8080 so the `/api` proxy can forward requests once endpoints exist.

## Available Scripts

- `npm run dev` – Vite dev server with hot module reload.
- `npm run build` – Production build output in `dist/`.
- `npm run preview` – Preview the production build locally.
- `npm run lint` – Basic linting for source files.

## Project Structure

```
frontend/
├── index.html
├── package.json
├── src
│   ├── App.jsx
│   ├── components
│   │   ├── ChatWindow.jsx
│   │   ├── ConversationHeader.jsx
│   │   ├── ConversationList.jsx
│   │   ├── MessageBubble.jsx
│   │   └── MessageInput.jsx
│   ├── main.jsx
│   └── styles.css
└── vite.config.js
```

Mock data powers the chat view for now. Replace with real API calls once backend endpoints are available.
