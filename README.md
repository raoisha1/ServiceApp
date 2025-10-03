# ServiceApp

Customer support assistant with a Spring Boot backend, React operator console, and on-device AI replies via Ollama.

## Purpose
Provide support engineers with a unified console where they can review conversations, ask an AI copilot for suggested replies, and keep all history persisted in PostgreSQL. The project demonstrates a lightweight full-stack setup that you can extend with real knowledge bases, escalations, and agent tooling.

## Tech Stack
- **Backend**: Spring Boot 3, Spring Data JPA, Spring WebFlux (Ollama client), Hibernate 6, PostgreSQL
- **AI**: Ollama (local LLaMA-compatible models), WebClient integration
- **Frontend**: React 18 with Vite, modern chat UI components, Fetch API
- **Testing**: Spring Boot Test + MockMvc, Jest not yet configured for the frontend
- **Build / Tooling**: Gradle, npm, Docker Compose for local Postgres

## Repository Layout
- `backend/` – Spring Boot project (Gradle wrapper, Java sources, tests)
- `frontend/` – React operator console (Vite, JSX components)
- `docker-compose.yml` – Local Postgres instance for development

## Getting Started
1. Start Postgres
   ```bash
   docker compose up -d
   ```
2. Run the backend
   ```bash
   cd backend
   ./gradlew bootRun
   ```
3. Install the frontend deps and run the dev server
   ```bash
   cd ../frontend
   npm install
   npm run dev
   ```
4. Install and run Ollama (https://ollama.com). Pull a model, e.g. `ollama pull llama3`, and ensure the daemon is running.

Open `http://localhost:5173` to use the chat interface. Conversations and messages are stored in Postgres; the **Ask AI** button streams replies through the Spring Boot → Ollama integration.

## API Overview
- `GET /api/conversations` — list conversations ordered by most recent activity
- `POST /api/conversations` — create a new conversation `{ "customerName": "Bob" }`
- `GET /api/conversations/{id}/messages` — fetch ordered message history
- `POST /api/conversations/{id}/messages` — append a message `{ "sender": "CUSTOMER", "content": "Hi" }`
- `POST /api/conversations/{id}/assist` — (optionally body `{ "message": "Draft a reply" }`) request an AI-generated answer

## Next Steps
- Hook in authentication and user roles
- Add RAG/knowledge-base lookups before calling the LLM
- Stream responses to the frontend for a live typing feel
- Build a proper conversation creation form and metadata filters
