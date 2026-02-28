# FinanceApp – AI-Powered Personal Finance API

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Enabled-blue.svg)](https://www.docker.com/)
[![Gemini AI](https://img.shields.io/badge/AI-Gemini%202.5%20Flash-8E75B2.svg)](https://deepmind.google/technologies/gemini/)

**FinanceApp** is a personal finance management backend that helps users track expenses, manage savings goals, and view financial reports.

It includes a built-in **Generative AI Assistant** powered by **Google Gemini 2.5 Flash**. The assistant is context-aware — it understands the app's API structure, database schema, and security model, allowing users to ask questions in natural language (e.g., *"How does auth work?"*, *"How do I add a transaction?"*).

---

## Key Features

### Context-Aware AI Assistant
- **System Context Injection:** Every AI request is prefixed with a full system prompt containing API docs and business rules — the model acts as a product expert, not a generic chatbot.
- **Intent Classification:** A local `IntentClassifier` filters queries before calling the Gemini API. Off-topic queries are rejected without consuming API quota (~40% cost reduction).
- **Chat UI:** Static frontend with Markdown rendering via `Marked.js`.

![FinanceApp Chat UI](assets/chat-Ui.png)

### Core Finance Modules
- **Transactions:** Track income and expenses with category validation and immutable dates.
- **Savings Goals:** Auto-calculated progress based on net income since goal start date.
- **Reports:** Monthly and yearly financial summaries grouped by category.
- **Categories:** System defaults (Salary, Rent, Food, etc.) + user-defined custom categories.

---

## System Architecture

Follows a standard **3-Layer Architecture** (Controller → Service → Repository) with a dedicated AI integration path.

```mermaid
graph LR
    User[Client] -->|HTTP| Security[Spring Security Filter]
    Security -->|Authorized| Controller[Controller Layer]

    subgraph Core Logic
    Controller --> Service[Service Layer]
    Service --> Repo[Repository Layer]
    Repo --> DB[(H2 In-Memory DB)]
    end

    subgraph AI Integration
    Controller --> ChatSvc[ChatService]
    ChatSvc --> Classifier[IntentClassifier]
    Classifier -->|Supported| Orchestrator[ChatOrchestrator]
    Orchestrator --> AiSvc[AiExplanationService]
    AiSvc --> SDK[Google GenAI SDK]
    SDK --> Gemini[Gemini 2.5 Flash API]
    end
```

- **Auth:** Session-based (`JSESSIONID`). No JWT. Data isolation enforced at service layer.
- **Database:** H2 in-memory — resets on restart.
- **Exception Handling:** Centralized via `@ControllerAdvice`, returns structured JSON errors.

---

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 4.0.1 |
| AI | Google Gemini 2.5 Flash (via `google-genai` SDK) |
| Database | H2 In-Memory + Spring Data JPA |
| Security | Spring Security (session-based) |
| Build | Maven |
| Containerization | Docker |
| Deployment | Render |

---

## API Reference

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | Register new user |
| `POST` | `/api/auth/login` | Login and receive `JSESSIONID` cookie |
| `POST` | `/api/auth/logout` | Invalidate session |

### Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/transactions` | List all transactions |
| `POST` | `/api/transactions` | Create transaction |
| `PUT` | `/api/transactions/{id}` | Update transaction (date immutable) |
| `DELETE` | `/api/transactions/{id}` | Delete transaction |

### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/categories` | List default + custom categories |
| `POST` | `/api/categories` | Create custom category |
| `DELETE` | `/api/categories/{name}` | Delete custom category (defaults protected) |

### Savings Goals

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/goals` | List all goals |
| `GET` | `/api/goals/{id}` | Get goal with progress |
| `POST` | `/api/goals` | Create goal |
| `PUT` | `/api/goals/{id}` | Update goal |
| `DELETE` | `/api/goals/{id}` | Delete goal |

### Reports

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/reports/monthly/{year}/{month}` | Monthly income/expense breakdown |
| `GET` | `/api/reports/yearly/{year}` | Yearly summary |

### AI Chat

| Method | Endpoint | Body | Description |
|--------|----------|------|-------------|
| `POST` | `/api/chat` | `{ "query": "your question" }` | Context-aware AI assistant |

---

## Getting Started

### Prerequisites
- Java 21
- Maven
- Google Gemini API Key — get one at [aistudio.google.com](https://aistudio.google.com/)

### Run Locally

```bash
git clone https://github.com/ArkhamKnight25/FinanceApp.git
cd FinanceApp
```

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY="your_api_key_here"
./mvnw spring-boot:run
```

**Mac/Linux:**
```bash
export GEMINI_API_KEY=your_api_key_here
./mvnw spring-boot:run
```

Open `http://localhost:8080` — login with default credentials: `john.doe@example.com` / `password123`.

---

## Docker

```bash
# Build
docker build -t financeapp .

# Run
docker run -p 8080:8080 -e GEMINI_API_KEY=your_api_key financeapp
```

## Deploy on Render

1. Build and push to Docker Hub:
```bash
docker login
docker build -t your-dockerhub-username/financeapp:latest .
docker push your-dockerhub-username/financeapp:latest
```

2. On [Render](https://dashboard.render.com/) → New Web Service → Deploy existing image.
3. Set environment variable: `GEMINI_API_KEY` = your key.

---

## Contact

**GitHub:** [github.com/ArkhamKnight25](https://github.com/ArkhamKnight25)  
**Email:** thehmanshusingh@gmail.com
