# Chess Engine — Implementation Plan

## Stack Decision

| Layer | Technology | Why |
|---|---|---|
| Backend | Java 17 + Spring Boot 3 | Strong OOP/type system maps naturally to chess domain; built-in WebSocket (STOMP) support |
| Frontend | Next.js 14 (TypeScript) | React-based, easy SSR, good component model for a board UI |
| Communication | REST only (no WebSocket needed — both players share one tab) |
| Build | Maven (backend), npm (frontend) |

> **Simpler alternative considered:** FastAPI (Python) + Next.js — easier backend bootstrap,
> but Java's type system is genuinely better for domain modeling here. Sticking with Spring Boot.

---

## Project Structure

```
tekkion/
├── backend/                        # Spring Boot
│   └── src/
│       ├── main/java/com/tekkion/chess/
│       │   ├── ChessApplication.java
│       │   ├── domain/
│       │   │   ├── model/
│       │   │   │   ├── Board.java          # Grid + positional state
│       │   │   │   ├── Game.java           # Turn order, game lifecycle
│       │   │   │   ├── Move.java           # (from, to, type, promotionPiece)
│       │   │   │   ├── Position.java       # (row, col) value object
│       │   │   │   ├── Player.java         # WHITE / BLACK enum
│       │   │   │   ├── GameState.java      # ONGOING / CHECK / CHECKMATE / STALEMATE
│       │   │   │   └── pieces/
│       │   │   │       ├── Piece.java      # Abstract base
│       │   │   │       ├── King.java
│       │   │   │       ├── Queen.java
│       │   │   │       ├── Rook.java
│       │   │   │       ├── Bishop.java
│       │   │   │       ├── Knight.java
│       │   │   │       └── Pawn.java
│       │   │   └── service/
│       │   │       ├── GameService.java            # Orchestrates game lifecycle
│       │   │       ├── MoveValidationService.java  # Full validation pipeline
│       │   │       └── CheckDetectionService.java  # Is king in check?
│       │   ├── api/
│       │   │   ├── controller/
│       │   │   │   └── GameController.java
│       │   │   └── dto/
│       │   │       ├── MoveRequest.java
│       │   │       ├── GameResponse.java
│       │   │       ├── BoardStateResponse.java
│       │   │       └── LegalMovesResponse.java
│       │   └── config/
│       │       └── WebConfig.java          # CORS config
│       └── test/...
└── frontend/                       # Next.js
    └── src/
        ├── app/
        │   └── page.tsx                    # Single page — home + active game view
        ├── components/
        │   ├── Board.tsx                   # 8x8 grid renderer
        │   ├── Square.tsx                  # Individual cell
        │   ├── ChessPiece.tsx              # Piece SVG renderer
        │   ├── PromotionModal.tsx          # Piece selection on promotion
        │   └── GameStatus.tsx              # Check/mate/stalemate banner
        ├── hooks/
        │   └── useChessGame.ts             # State + API interaction logic
        ├── lib/
        │   └── api.ts                      # Typed fetch wrappers
        └── types/
            └── chess.ts                    # Shared TypeScript types
```

---

## Domain Model (Backend)

### Key design decisions

**Piece hierarchy**
```
Piece (abstract)
  ├── getPseudoLegalMoves(board): List<Move>   ← each piece implements this
  ├── color: Player
  ├── hasMoved: boolean                        ← needed for castling
  └── subclasses: King, Queen, Rook, Bishop, Knight, Pawn
```
Each piece returns *pseudo-legal* moves (geometrically valid, ignores check).
`MoveValidationService` then filters these down to *legal* moves (not leaving king in check).

**Board**
- 2D array `Piece[8][8]` (null = empty)
- Tracks `enPassantTarget: Position` — set after a pawn double-push, cleared every other move
- Does NOT hold game logic — that lives in services

**Move**
```java
record Move(Position from, Position to, MoveType type, PieceType promotionPiece)
```
`MoveType` enum: `NORMAL`, `CASTLE_KINGSIDE`, `CASTLE_QUEENSIDE`, `EN_PASSANT`, `PROMOTION`

**Game**
- Holds `Board`, `currentPlayer`, `GameState`, `moveHistory`
- `moveHistory` is a `List<Move>` — needed for threefold repetition (future) and en passant tracking
- Lives in an in-memory store keyed by `gameId` (UUID)
- Frontend stores `gameId` in React state — no URL routing needed since both players share one tab

---

## Move Validation Pipeline

Every `POST /games/{id}/moves` passes through this ordered chain:

```
1. Coordinates within [0,7] × [0,7]
2. Source square is not empty
3. Piece at source belongs to currentPlayer
4. Move is in piece.getPseudoLegalMoves(board)       ← piece-specific geometry
5. Path is clear for sliding pieces (rook/bishop/queen)
6. Destination not occupied by friendly piece
7. Apply move on a COPY of the board
8. King of currentPlayer is not in check on the copy
   └── if in check → reject
9. Detect post-move state: check / checkmate / stalemate
10. Commit move to real board, flip currentPlayer
```

Step 5 is embedded inside each slider's `getPseudoLegalMoves` — they only emit moves along a clear path.
Steps 7–8 use a board copy (not undo-move). Simpler, correct, fast enough for a game engine.

---

## Special Rules Implementation

### Castling
- **Conditions:** King and the relevant Rook have `hasMoved == false`
- Squares between king and rook are empty
- King's current square, the square it passes through, and the destination are all not under attack
- Encoded as `MoveType.CASTLE_KINGSIDE` or `CASTLE_QUEENSIDE`
- On commit: move king 2 squares, teleport rook to the other side of king

### En Passant
- After any pawn double-push, `board.enPassantTarget` is set to the skipped square
- Opponent pawn adjacent to that file can capture diagonally to `enPassantTarget`
- On commit: move pawn diagonally, remove the captured pawn (which is NOT on the destination square)
- `enPassantTarget` is cleared at the start of every other move

### Pawn Promotion
- Detected when a pawn lands on rank 0 (black) or rank 7 (white)
- Backend expects `promotionPiece` field in `MoveRequest` when this happens
- If `promotionPiece` is missing on a promotion move → return 400 with clear error
- Frontend shows `PromotionModal` before sending the move request

---

## API Design

### Endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/games` | Create new game; body: `{ boardSize: 8 }` |
| `GET` | `/api/games/{id}` | Full board state + game status |
| `POST` | `/api/games/{id}/moves` | Submit a move |
| `GET` | `/api/games/{id}/legal-moves?from=e2` | Legal destinations for a piece |

### Request / Response shapes

**POST /api/games/{id}/moves — request**
```json
{ "from": "e2", "to": "e4", "promotionPiece": null }
```

**GET /api/games/{id} — response**
```json
{
  "gameId": "uuid",
  "board": [[ { "type": "ROOK", "color": "WHITE" }, ... ]],
  "currentPlayer": "BLACK",
  "gameState": "CHECK",
  "lastMove": { "from": "e2", "to": "e4", "type": "NORMAL" },
  "legalMoves": {}
}
```

Square notation uses algebraic (`e2`) — converted to (row, col) internally.

---

## Frontend Flow

### UX interaction model
1. Player clicks a piece → `GET /legal-moves?from=e2` → highlight valid destination squares
2. Player clicks a destination square → build `MoveRequest`, `POST /moves`
3. If response requires promotion → show `PromotionModal`, wait for selection, then POST with `promotionPiece`
4. On success → update board state, flip turn indicator
5. If `gameState` is `CHECKMATE` or `STALEMATE` → show end-game banner

### State managed in `useChessGame` hook
- `boardState` — 8×8 piece grid
- `selectedSquare` — currently clicked piece
- `legalMoves` — highlighted squares
- `currentPlayer`, `gameState`
- `pendingPromotion` — triggers modal

---

## Implementation Phases

### Phase 1 — Core Domain (no Spring, pure Java)
- [ ] `Position`, `Player`, `GameState`, `MoveType` value types
- [ ] `Piece` abstract class + all 6 subclasses with `getPseudoLegalMoves`
- [ ] `Board` — grid, init, `hasMoved` tracking, `enPassantTarget`
- [ ] Unit tests for every piece's movement on an empty/populated board

### Phase 2 — Game Logic Services
- [ ] `CheckDetectionService` — is a given king attacked?
- [ ] `MoveValidationService` — full 10-step pipeline
- [ ] `GameService` — `createGame`, `applyMove`, `getGameState`
- [ ] Special move handling: castling, en passant, promotion
- [ ] Checkmate / stalemate detection
- [ ] Unit tests: check, checkmate (fool's mate, scholar's mate), stalemate, each special rule

### Phase 3 — Spring Boot API
- [ ] `GameController` — wire endpoints to `GameService`
- [ ] DTOs + algebraic notation ↔ (row, col) converter
- [ ] In-memory game store (`ConcurrentHashMap<UUID, Game>`)
- [ ] CORS config in `WebConfig` for localhost:3000
- [ ] API-level tests with MockMvc

### Phase 4 — Next.js Frontend
- [ ] `chess.ts` types mirroring backend DTOs
- [ ] `api.ts` — typed fetch wrappers for all 4 endpoints
- [ ] `Board` + `Square` + `ChessPiece` components (SVG pieces from lichess open set)
- [ ] Click-to-move flow wired through `useChessGame`
- [ ] `PromotionModal`
- [ ] `GameStatus` banner for check/checkmate/stalemate
- [ ] "New Game" button resets state and creates a fresh game via `POST /api/games`
- [ ] Turn indicator shows whose turn it is (White / Black) — both players read this and hand off the keyboard

### Phase 5 — Polish & Testing
- [ ] End-to-end: play a full game (fool's mate, en passant, castling)
- [ ] Board size validation (reject non-8x8 with clear error)
- [ ] Error states on frontend (invalid move flash, disconnected state)
- [ ] README with setup instructions

---

## Assumptions & Limitations

| Item | Decision |
|---|---|
| Board size | Only 8×8 supported; other sizes rejected at game creation |
| Two players | Both players share one browser tab and take turns at the same machine |
| Pawn promotion | Always prompted; no auto-queen |
| 50-move rule | Not implemented (out of scope) |
| Threefold repetition | Not implemented (out of scope) |
| Game persistence | In-memory only; restarting the server loses all games |
| Time controls | Not implemented |
| WebSocket | Not needed — single-tab model eliminates the need entirely |

---

## Draw Conditions — Note

The two missing draw rules (50-move, threefold repetition) are standard but non-trivial to add cleanly:
- **50-move rule**: count half-moves since last pawn move or capture; reset on those events
- **Threefold repetition**: hash board state + castling rights + en passant target after each move; if a state appears 3 times → draw

Both can be added to `GameService` post-Phase 2 without touching the domain model.
