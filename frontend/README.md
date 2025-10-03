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
3. Ensure the Spring Boot backend runs on http://localhost:8080 (`cd ../backend && ./gradlew bootRun`) so the `/api` proxy can forward requests.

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

The app fetches live conversation data from the backend and can request AI replies via the **Ask AI** action.
