# Chess Engine - Implementation Plan & Phase-Wise Tasks

## 1. Problem Understanding
The goal is to build a full-stack Chess Engine where two players share a single screen (browser tab) to play. The project relies on a Spring Boot (Java 17) backend for strong domain modeling and rule validation, and a Next.js (React) frontend for rendering the board and handling user interactions. 

The backend holds the source of truth for the game state and enforces all rules including special moves like castling, en passant, and pawn promotion. The communication is purely REST-based.

## 2. Assumptions & Constraints
* **Board Size**: Strictly 8x8.
* **Multiplayer**: Local multiplayer only (pass-and-play). Both players share the same screen. No WebSockets needed.
* **Game Persistence**: In-memory only (e.g., `ConcurrentHashMap`). Games are lost on server restart.
* **Draw Conditions**: The 50-move rule and threefold repetition are explicitly out of scope for the MVP.
* **Pawn Promotion**: Always prompts the user; no auto-queening.
* **Data Consistency**: Strict server-side validation guarantees that the frontend cannot make illegal moves.

## 3. High-Level Design (HLD) & Low-Level Design (LLD) Principles
* **Domain-Driven Design**: The core chess logic (Pieces, Board, Move) will be isolated from the Spring framework.
* **Separation of Concerns**: Pieces only calculate "pseudo-legal" geometry. `MoveValidationService` filters out moves that leave the king in check. `GameService` orchestrates state mutations.
* **Immutability & Testing**: Where possible, use value objects (e.g., `Position`, `Move`). Validations should happen on deep copies of the `Board` to avoid mutating active game state during check-detection.
* **Naming**: Java files use camelCase (and PascalCase for classes). Standard clean code practices will be enforced.

---

## 4. Phase-Wise Task Breakdown

### Phase 1: Core Domain (Pure Java, No Spring dependencies)
*Goal: Establish the base building blocks of the game, including the grid and basic piece movement rules.*
* **Task 1.1: Value Types Implementation [COMPLETE]**
  * Implement `Position` (row, col).
  * Implement `Player` (WHITE, BLACK).
  * Implement `GameState` (ONGOING, CHECK, CHECKMATE, STALEMATE).
  * Implement `MoveType` (NORMAL, CASTLE_KINGSIDE, CASTLE_QUEENSIDE, EN_PASSANT, PROMOTION).
  * Implement `Move` record containing from, to, type, and promotionPiece.
* **Task 1.2: Abstract `Piece` & Subclasses [COMPLETE]**
  * Create `Piece` abstract class with `getPseudoLegalMoves(board)`, `color`, and `hasMoved` state.
  * Implement `King`, `Queen`, `Rook`, `Bishop`, `Knight`, `Pawn` overriding `getPseudoLegalMoves()`.
  * *Testing*: Add unit tests for every piece verifying pseudo-legal moves on an empty board and with friendly/enemy pieces blocking paths.
* **Task 1.3: The `Board` Model [COMPLETE]**
  * Implement an 8x8 `Piece[][]` grid.
  * Implement methods for placing pieces, removing pieces, and moving pieces.
  * Track `enPassantTarget` (a `Position`).
  * Implement deep copy functionality (essential for move validation).
  * *Testing*: Board initialization and basic placement unit tests.

### Phase 2: Game Logic Services
*Goal: Enforce rules, checks, turn-taking, and determine win/loss conditions.*
* **Task 2.1: `CheckDetectionService` [COMPLETE]**
  * Implement logic to determine if a specific player's King is under attack by any opponent piece.
  * *Testing*: Unit tests for detecting checks from various angles and pieces.
* **Task 2.2: `MoveValidationService` [COMPLETE]**
  * Implement the 10-step validation pipeline defined in the plan (coordinate checks, turn verification, pseudo-legal validation, king safety simulation).
  * *Testing*: Ensure illegal moves (like moving pinned pieces) are correctly rejected.
* **Task 2.3: `GameService` and Special Moves [COMPLETE]**
  * Manage `Game` instances (holding `Board`, `currentPlayer`, `GameState`, `moveHistory`).
  * Implement apply move logic including side-effects for Castling (moving the rook), En Passant (removing the captured pawn), and Promotion (replacing the piece).
  * Detect checkmate and stalemate at the end of each turn.
  * *Testing*: Complete game flow tests including Scholar's Mate, Fool's mate, and stalemate triggers.

### Phase 3: Spring Boot API & Persistence
*Goal: Expose the engine over a REST API.*
* **Task 3.1: DTOs & Mapping [COMPLETE]**
  * Define `MoveRequest`, `GameResponse`, `BoardStateResponse`, `LegalMovesResponse`.
  * Create mappers to translate algebraic notation (e.g., 'e2') to 0-indexed `Position` objects.
* **Task 3.2: API Endpoints (`GameController`) [COMPLETE]**
  * Implement `POST /api/games` (create game).
  * Implement `GET /api/games/{id}` (fetch state).
  * Implement `POST /api/games/{id}/moves` (submit move).
  * Implement `GET /api/games/{id}/legal-moves?from=e2` (fetch destinations).
* **Task 3.3: In-Memory Datastore & Config [COMPLETE]**
  * Wrap game storage in a `ConcurrentHashMap` inside `GameService` or a dedicated Repository.
  * Configure CORS in `WebConfig` allowing `localhost:3000`.
* **Task 3.4: API Tests [COMPLETE]**
  * Use `MockMvc` to write integration tests validating REST request/response shapes and error handling (e.g., 400 Bad Request on missing promotion piece).

### Phase 4: Next.js Frontend
*Goal: Build the user interface to render the board and play the game.*
* **Task 4.1: TypeScript & API Setup [COMPLETE]**
  * Create types in `types/chess.ts` that exactly match the backend DTOs.
  * Create `lib/api.ts` with fully typed fetch wrappers for the API endpoints.
* **Task 4.2: Core UI Components [COMPLETE]**
  * Implement `Square` and `ChessPiece` components (using SVGs).
  * Implement `Board` component rendering the 8x8 grid.
* **Task 4.3: State Management Hook [COMPLETE]**
  * Develop `useChessGame.ts` to manage fetching the board, storing the selected square, highlighted legal moves, and the active turn.
* **Task 4.4: UI Interaction Flow [COMPLETE]**
  * Wire up click handlers: Click piece -> Fetch legal moves -> Click destination -> POST move -> Refresh board.
* **Task 4.5: Special UI elements [COMPLETE]**
  * Implement `PromotionModal` intercepting pawn promotion moves.
  * Implement `GameStatus` banner showing Check, Checkmate, or Stalemate.
  * Implement Turn Indicator.

### Phase 5: Polish & Testing
*Goal: Ensure a production-grade user experience and code quality.*
* **Task 5.1: End-to-End Validation**
  * Manually play full games covering edge cases (castling through check, en passant capture).
* **Task 5.2: Error Handling & UX**
  * Implement visual feedback for rejected/invalid moves.
  * Handle network disconnects gracefully.
* **Task 5.3: Documentation**
  * Write `README.md` containing run instructions for both frontend and backend.
