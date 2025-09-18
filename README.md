# Webhook Inbox (RequestBin Clone)

A developer tool to **capture, inspect, and replay webhooks**.  
Built with **Spring Boot, PostgreSQL, Docker Compose, and SSE**.

---

## 🚀 Features

- Create unique inboxes → `/in/{slug}`
- Capture **any HTTP method** (POST, PUT, GET, DELETE…)
- Store headers, body, query params, IP, timestamp in Postgres
- List last N events for an inbox (`/api/inboxes/{slug}/events`)
- Live stream events in browser via **Server-Sent Events (SSE)**
- Replay any event to another URL with one click
- Admin endpoints secured via **X-Admin-Token**

---

## ⚡ Quick Start

```bash
# Start Postgres via Docker
docker compose up -d

# Run Spring Boot app (from IDE or CLI)
./mvnw spring-boot:run
```  

## 🔑 Admin Token

All /api/** routes require an admin token:
```bash
X-Admin-Token: dev-admin-123
```
## 🧪 Example Usage
1. Create inbox
```bash
   curl -X POST http://localhost:8080/api/inboxes \
   -H "X-Admin-Token: dev-admin-123" \
   -H "Content-Type: application/json" \
   -d '{ "name": "demo" }'
```

Response:
```bash
{
"slug": "b3b2f9e7-12a4-43a3-bf4e-5c9a0a5c7c0e",
"url": "http://localhost:8080/in/b3b2f9e7-12a4-43a3-bf4e-5c9a0a5c7c0e"
}
```

2. Send webhook
```bash
   curl -X POST http://localhost:8080/in/<slug> \
   -H "Content-Type: application/json" \
   -d '{"hello":"world"}'
```
3. List events
```bash
   curl -H "X-Admin-Token: dev-admin-123" \
   "http://localhost:8080/api/inboxes/<slug>/events?limit=50"
```
4. Replay event
```bash
   curl -X POST http://localhost:8080/api/events/<eventId>/replay \
   -H "X-Admin-Token: dev-admin-123" \
   -H "Content-Type: application/json" \
   -d '{ "targetUrl": "https://httpbin.org/post" }'
```
## 🌐 Live Tail (SSE)
```bash
Run the app, open http://localhost:8080/

Enter your inbox slug

Watch incoming webhooks stream in real time
```

## 🛠 Tech Stack
```bash
Spring Boot 3 (Java 21)

PostgreSQL 15

Docker Compose

SSE (Server-Sent Events)

WebClient for replay requests

Lombok for boilerplate reduction
```

## 📦 Project Structure
```bash
src/main/java/io/webhookinbox/server/
config/       -> Admin token filter, WebClient, CORS
controller/   -> REST controllers (Inbox, Webhook, Replay)
dto/          -> Data Transfer Objects
model/        -> JPA entities (Inbox, Event, ReplayAttempt)
repository/   -> Spring Data JPA repos
service/      -> Business logic (event capture, SSE, replay)

src/main/resources/static/
index.html    -> SSE live tail UI
app.js        -> SSE client script
```
## 📌 Notes
```bash
Default DB: jdbc:postgresql://localhost:5432/webhook_db

Username: postgres

Password: root

Admin token: dev-admin-123 (change in application.properties for prod)
```
## Optional DB optimization:
```bash
CREATE INDEX IF NOT EXISTS idx_event_inbox_time
ON events(inbox_id, received_at DESC);
```
## 👨‍💻 Author
```bash
Built by Rajesh as a real-world backend project for debugging webhook integrations.
```
---

Do you want me to also create a **short tagline + topics** list (like `spring-boot`, `postgresql`, `webhooks`, `sse`, `docker`) so you can paste it into your GitHub repo settings and make it discoverable?
