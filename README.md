<h1 align="center">🎮 Tickbound — Real-Time Multiplayer Game Server</h1>

<p align="center">
  <img src="https://img.shields.io/badge/java-17-blue">
  <img src="https://img.shields.io/badge/netty-4.1-purple">
  <img src="https://img.shields.io/badge/maven-build-brightgreen">
  <img src="https://img.shields.io/badge/license-MIT-orange">
  <img src="https://img.shields.io/badge/status-active-success">
</p>

<p align="center">
  A minimal but production-inspired multiplayer game server featuring an authoritative server model,
  deterministic game loop, Netty-based non-blocking I/O, and real-time state broadcasting.
</p>

---

## 🚀 Features

✅ **Authoritative Server**
- Prevents cheating by simulating the world server-side.

✅ **Fixed Timestep Game Loop**
- 20 ticks/sec simulation using `ScheduledExecutorService`.

✅ **Concurrent Input Queues**
- Per-player input buffering (`ConcurrentLinkedQueue`).

✅ **Netty Pipeline**
- Line-based framing
- UTF-8 decoding
- Channel handlers

✅ **Real-Time Snapshot Broadcasting**
- Server sends world state regularly to all clients.

✅ **Dynamic Player UUID Assignment**
- Uniquely identifies connections.

✅ **Thread-Safe World State**
- Backed by `ConcurrentHashMap`.

---

## ✨ Next-Level Enhancements (Included)

| Feature | Why It Matters |
|--------|----------------|
| `/say` and `/name` chat commands | Social layer |
| Heartbeats / timeouts | Idle detection |
| Rate limiting | Anti-flood protection |
| UUID forging prevention | Security |
| World boundaries | Cheat prevention |
| Authoritative physics | Anti-teleport |

---

## 🧠 Architecture
Client → Netty Channel → Input Queue → GameLoop → WorldState → Broadcast Snapshot → Clients

- **Non-blocking I/O** via Netty’s event loop
- **Deterministic game updates** every tick
- **Concurrent maps** for safe multithreading
- **Backpressure** via queues

---

## 📦 Tech Stack

- Java 17
- Netty (NIO Networking)
- SLF4J (Logging)
- Maven (Dependency management)

---

## 📡 Protocol

### Commands

MOVE dx dy
/say hello everyone
/name Dave
PING


### Snapshot

SNAPSHOT
<playerId> <x> <y>


---

## 🔐 Security Considerations

- Clients cannot modify UUID
- Server clamps world boundaries
- Actions rate-limited
- Idle players timed out
- Updates simulated server-side

---

## 🏃‍♂️ Running the Server

```bash
mvn clean package
java -jar target/Tickbound-server.jar
```
## 🧪 Running the Client Simulator
```bash
 java -cp target/Tickbound-server.jar org.project.client.ClientSim
