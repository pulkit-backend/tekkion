package com.tekkion.chess.domain.service;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Game;
import com.tekkion.chess.domain.model.GameState;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.MoveType;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;
import com.tekkion.chess.domain.model.pieces.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {

    private final MoveValidationService moveValidationService;
    private final CheckDetectionService checkDetectionService;
    
    private final Map<String, Game> activeGames = new ConcurrentHashMap<>();

    public GameService(MoveValidationService moveValidationService, CheckDetectionService checkDetectionService) {
        this.moveValidationService = moveValidationService;
        this.checkDetectionService = checkDetectionService;
    }

    public Game createGame() {
        Board board = new Board();
        initializeStandardBoard(board);
        Game game = new Game(board);
        activeGames.put(game.getId(), game);
        return game;
    }

    public Game getGame(String gameId) {
        return activeGames.get(gameId);
    }

    public Game applyMove(String gameId, Move move) {
        Game game = getGame(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }

        if (game.getState() == GameState.CHECKMATE || game.getState() == GameState.STALEMATE) {
            throw new IllegalStateException("Game is already over");
        }

        Move resolvedMove = moveValidationService.validateAndResolveMove(game, move);
        if (resolvedMove == null) {
            throw new IllegalArgumentException("Invalid move");
        }

        Board board = game.getBoard();
        game.getBoardHistory().add(board.copy());
        
        Position newEnPassantTarget = null;
        if (board.getPiece(resolvedMove.from()).getType() == PieceType.PAWN && Math.abs(resolvedMove.from().row() - resolvedMove.to().row()) == 2) {
            int targetRow = (resolvedMove.from().row() + resolvedMove.to().row()) / 2;
            newEnPassantTarget = new Position(targetRow, resolvedMove.from().col());
        }

        applyRealMoveMutator(board, resolvedMove);
        board.setEnPassantTarget(newEnPassantTarget);

        game.addMove(resolvedMove);
        game.setCurrentPlayer(game.getCurrentPlayer().opponent());

        updateGameState(game);

        return game;
    }

    public Game undoMove(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }

        if (game.getBoardHistory().isEmpty()) {
            throw new IllegalStateException("No moves to undo");
        }

        Board previousBoard = game.getBoardHistory().remove(game.getBoardHistory().size() - 1);
        game.setBoard(previousBoard);

        game.getMoveHistory().remove(game.getMoveHistory().size() - 1);
        game.setCurrentPlayer(game.getCurrentPlayer().opponent());

        updateGameState(game);

        return game;
    }

    private void applyRealMoveMutator(Board board, Move move) {
        if (move.type() == MoveType.EN_PASSANT) {
            Position epTarget = board.getEnPassantTarget();
            if (epTarget != null) {
                int capturedRow = move.from().row();
                int capturedCol = move.to().col();
                board.removePiece(new Position(capturedRow, capturedCol));
            }
        } else if (move.type() == MoveType.CASTLE_KINGSIDE) {
            int row = move.from().row();
            board.movePiece(new Position(row, 7), new Position(row, 5));
        } else if (move.type() == MoveType.CASTLE_QUEENSIDE) {
            int row = move.from().row();
            board.movePiece(new Position(row, 0), new Position(row, 3));
        }
        
        board.movePiece(move.from(), move.to());
        
        if (move.type() == MoveType.PROMOTION && move.promotionPiece() != null) {
            Player color = board.getPiece(move.to()).getColor();
            Piece newPiece = switch (move.promotionPiece()) {
                case QUEEN -> new Queen(color);
                case ROOK -> new Rook(color);
                case BISHOP -> new Bishop(color);
                case KNIGHT -> new Knight(color);
                default -> throw new IllegalStateException("Invalid promotion piece");
            };
            board.setPiece(move.to(), newPiece);
        }
    }

    private void updateGameState(Game game) {
        Board board = game.getBoard();
        Player currentPlayer = game.getCurrentPlayer();
        
        boolean inCheck = checkDetectionService.isKingInCheck(board, currentPlayer);
        boolean hasLegalMoves = false;
        
        outer:
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.getPiece(pos);
                if (piece != null && piece.getColor() == currentPlayer) {
                    List<Move> legalMoves = moveValidationService.getLegalMoves(game, pos);
                    if (!legalMoves.isEmpty()) {
                        hasLegalMoves = true;
                        break outer;
                    }
                }
            }
        }
        
        if (inCheck) {
            game.setState(hasLegalMoves ? GameState.CHECK : GameState.CHECKMATE);
        } else {
            game.setState(hasLegalMoves ? GameState.ONGOING : GameState.STALEMATE);
        }
    }

    private void initializeStandardBoard(Board board) {
        board.setPiece(new Position(7, 0), new Rook(Player.BLACK));
        board.setPiece(new Position(7, 1), new Knight(Player.BLACK));
        board.setPiece(new Position(7, 2), new Bishop(Player.BLACK));
        board.setPiece(new Position(7, 3), new Queen(Player.BLACK));
        board.setPiece(new Position(7, 4), new King(Player.BLACK));
        board.setPiece(new Position(7, 5), new Bishop(Player.BLACK));
        board.setPiece(new Position(7, 6), new Knight(Player.BLACK));
        board.setPiece(new Position(7, 7), new Rook(Player.BLACK));
        for (int i = 0; i < 8; i++) {
            board.setPiece(new Position(6, i), new Pawn(Player.BLACK));
        }

        board.setPiece(new Position(0, 0), new Rook(Player.WHITE));
        board.setPiece(new Position(0, 1), new Knight(Player.WHITE));
        board.setPiece(new Position(0, 2), new Bishop(Player.WHITE));
        board.setPiece(new Position(0, 3), new Queen(Player.WHITE));
        board.setPiece(new Position(0, 4), new King(Player.WHITE));
        board.setPiece(new Position(0, 5), new Bishop(Player.WHITE));
        board.setPiece(new Position(0, 6), new Knight(Player.WHITE));
        board.setPiece(new Position(0, 7), new Rook(Player.WHITE));
        for (int i = 0; i < 8; i++) {
            board.setPiece(new Position(1, i), new Pawn(Player.WHITE));
        }
    }
}
