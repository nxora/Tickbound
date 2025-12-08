# ⚔️ TickBound — Game Server
> A high-performance, server-authoritative multiplayer game backend built in Java (Maven-based).

[![Java](https://img.shields.io/badge/Java-17-blue?style=for-the-badge&logo=openjdk)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-Automation-orange?style=for-the-badge&logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](LICENSE)
[![WebSockets](https://img.shields.io/badge/Protocol-WebSockets-yellow?style=for-the-badge&logo=websocket)]()
[![Contributions](https://img.shields.io/badge/Contributions-Welcome-lightgrey?style=for-the-badge)]()

---

## 🚀 Overview

**Tickbound** is a lightweight **real-time multiplayer game server** implemented in **Java** with **Maven**.  
It’s designed for **fast synchronization**, **secure player communication**, and **server-authoritative physics** — meaning the server decides *what’s real* and the clients simply visualize it.

This is ideal for:
- Realtime multiplayer games (2D/3D worlds)
- Game networking experiments
- Educational demos for client-server architecture
- Networked physics simulations

---

## 🧠 Core Features

### 🏷️ 1. Chat Commands & Tags
Players can send messages with slash commands like:

**/say Hello everyone!**  
**/name KnightRider**

- `/say`: broadcasts a message to all connected players.
- `/name`: updates the player’s nickname.
- Tagged messages are broadcast with rich metadata (player name, timestamp, etc.).

### ❤️ 2. Heartbeats & Timeouts
- The server sends **heartbeat packets** every few seconds to ensure active connections.
- If a client fails to respond within a set timeout, it’s automatically disconnected.
- This prevents **ghost players** and maintains server stability.

### ⚙️ 3. Rate Limiting
- Prevents abuse such as **chat spam**, **movement flooding**, or **fake packet injection**.
- Implemented using a **token bucket algorithm** — each player has a limited number of actions per second.
- If exceeded, the player is temporarily throttled or kicked.

### 🧩 4. UUID Forging Prevention
- Each player is assigned a **server-generated UUID** (universally unique identifier).
- The server verifies that every incoming message’s UUID matches the one originally assigned.
- This prevents malicious clients from **impersonating** others.

### 🌍 5. World Boundaries
- The world has fixed **boundaries (0–100 units)** in X and Y axes.
- If a player tries to move outside, their position is **clamped** or reset.
- Prevents cheating and off-map exploits.

### 🪐 6. Server Authoritative Physics
- The server, not the client, decides all movement and collisions.
- Clients send *intentions* (“move left”, “jump”), but the server computes the new position.
- Prevents desyncs and hacks — ensuring **deterministic**, cheat-resistant gameplay.

---

## 🧰 Tech Stack

| Layer | Technology                                | Purpose |
|:--|:------------------------------------------|:--|
| Core Language | **Java 20**                               | Modern, efficient backend logic |
| Build Tool | **Maven**                                 | Dependency management and modular build system |
| Networking | **Java WebSocket API (Tyrus / Jetty)**    | Realtime bi-directional communication |
| Concurrency | **ExecutorService / ScheduledThreadPool** | Manages client updates and heartbeat threads |
| Security | **UUID + Rate Limiting**                  | Prevents impersonation & abuse |
| Physics | **Server-Authoritative Movement Engine**  | Accurate, cheat-resistant world updates |

---

## 🕹️ How to Use

### 🧩 1. Clone the Repository
```bash
git clone https://github.com/dave-ai/Tickbound.git
cd Tickbound
```

### ⚙️ 2. Build the Project
```bash
mvn clean package

```
🚀 3. Run the Server
```bash
java -jar server/target/nebula-server.jar

```

### 💬 4. Connect a Client
You can use any WebSocket client like [websocat](https://github.com/vi/websocat) or a simple HTML/JS game frontend:
```markdown
const ws = new WebSocket("ws://localhost:8080");
ws.onmessage = (msg) => console.log(msg.data);
ws.send("/say Hello World");
```
### 🧠 Architecture Diagram


         ┌──────────────────────┐
         │       CLIENTS        │
         │ /say /move /name     │
         └────────┬─────────────┘
                  │ WebSocket
                  ▼
          ┌──────────────────────┐
          │   Nebula GameServer  │
          │  ──────────────────  │
          │  ✓ Heartbeat Check   │
          │  ✓ UUID Validation   │
          │  ✓ Rate Limiting     │
          │  ✓ Physics Engine    │
          └──────────────────────┘
                  │
                  ▼
          ┌──────────────────────┐
          │      World State     │
          │  (Player positions)  │
          └──────────────────────┘


## 🧩 Why This Project Matters

Modern multiplayer games rely on low-latency, authoritative, and secure backend systems.
Tickbound simulates how professional studios design real-world servers — teaching core principles like:

* Network synchronization
* Game tick loops
* Packet integrity validation
* Real-time physics
* Scalable message routing
* Perfect for developers who want to:
* Understand how online games really work
* Build their own MMO or 2D arena prototype
* Learn network concurrency, threads, and rate limiting

## 📜 License

MIT License — free for personal and commercial use.

## 🌟 Contributions

Pull requests are welcome!
If you have feature ideas (matchmaking, item trading, AI bots), submit an issue or PR.

# ✨ Author

Tickbound — Game Server created with ☕ + ⚙️ by [Daveora](https://github.com/davex-ai)
.
