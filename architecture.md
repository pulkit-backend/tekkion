# Chess Engine Architecture Document

## 1. System Overview
The system is a fully functional, production-ready backend engine for local-multiplayer Chess, coupled with a Next.js frontend. It strictly follows a Domain-Driven Design (DDD) inspired architecture to ensure the core chess logic is completely decoupled from the web layer and infrastructure.

## 2. Core Architecture & Design Principles

### 2.1 Domain-Driven Design (DDD)
The backend is divided into distinct layers to enforce SOLID principles and high cohesion:
* **Domain Model (`com.tekkion.chess.domain.model`)**: Pure Java. Contains value objects (`Position`, `Player`, `Move`) and entities (`Board`, `Game`, `Piece`). These classes have zero dependencies on the Spring Framework or external libraries.
* **Domain Services (`com.tekkion.chess.domain.service`)**: Orchestrates complex domain logic that doesn't belong in a single entity.
  * `CheckDetectionService`: Evaluates board states for threats against the King.
  * `MoveValidationService`: Implements a 10-step validation pipeline. Uses the **"Apply on Copy"** pattern to simulate moves and verify King safety before committing them to the real board.
  * `GameService`: Acts as the application boundary, orchestrating real mutations, tracking move history, and resolving checkmate/stalemate game states.
* **API Layer (`com.tekkion.chess.api`)**: Translates HTTP requests (REST) into domain operations using DTOs (`MoveRequest`, `GameResponse`) and Mappers (`PositionMapper`).

### 2.2 Object-Oriented Piece Logic
Instead of a massive switch statement, piece movement logic leverages polymorphism. The abstract `Piece` class mandates a `getPseudoLegalMoves(Board, Position)` strategy, which is overridden by specific classes (`King`, `Knight`, `Pawn`, etc.) based on their unique geometries.

## 3. Assumptions & Constraints Made (MVP)
To ship a clean, reliable v1 without over-engineering, the following assumptions were made:
1. **Pass-and-Play Multiplayer**: The engine supports local, single-tab play (White and Black play on the same screen). There is no active session management, matchmaking, or player authentication.
2. **Stateless REST**: The frontend communicates via stateless REST calls (`GET` and `POST`) rather than maintaining persistent WebSocket connections.
3. **In-Memory Storage**: Games are stored in a thread-safe `ConcurrentHashMap` keyed by UUID. There is no persistent database configured in the MVP.
4. **Simplified Draw Rules**: Stalemate is fully implemented. However, complex draw rules (e.g., 50-move rule, threefold repetition, insufficient material) are temporarily omitted for simplicity.
5. **Frontend Rendering**: The frontend uses standard Unicode chess characters (♔, ♘) rather than loading external SVGs to eliminate asset management complexity and third-party dependencies during initial bootstrapping.

## 4. Key Trade-offs & Future Considerations
As we scale to a production-grade live multiplayer environment, the following trade-offs will need to be addressed:

### 4.1 State Validation: Deep Copy Simulation vs. Make/Unmake
* **Current Approach**: We simulate moves by creating a deep copy of the `Board` matrix, applying the move, and checking for threats.
* **Trade-off**: This is extremely safe, highly readable, and prevents accidental mutation of the real board. However, object allocation for deep copies is memory-intensive and slightly slower.
* **Future**: For an AI engine or mass-scale simulation, we would migrate to a "Make/Unmake" pattern using a single mutable board array or Bitboards.

### 4.2 Storage: In-Memory Map vs. Redis/PostgreSQL
* **Current Approach**: `ConcurrentHashMap`.
* **Trade-off**: Blazing fast and requires zero infrastructure setup. However, games are lost on server restart, and the application cannot be horizontally scaled (scaled out to multiple instances) because state is bound to a single JVM.
* **Future**: Integrate Redis for fast game state retrieval (JSON blobs) or PostgreSQL for long-term game history storage and analytics.

### 4.3 Networking: REST vs. WebSockets
* **Current Approach**: REST polling/requests.
* **Trade-off**: Simple to implement, easy to cache, and highly compatible. However, for a real-time remote multiplayer game, REST requires constant polling to check if the opponent has moved, leading to high latency and unnecessary server load.
* **Future**: Transition to WebSockets (e.g., STOMP over SockJS) or Server-Sent Events (SSE) to push move updates to clients instantly.

### 4.4 Data Synchronization: Full State vs. Move Deltas
* **Current Approach**: The backend returns the entire board state (64 squares) after every move.
* **Trade-off**: Ensures the client is never out of sync. However, the payload size is larger.
* **Future**: Return only the delta (e.g., "piece X moved from A to B") to minimize network bandwidth.
