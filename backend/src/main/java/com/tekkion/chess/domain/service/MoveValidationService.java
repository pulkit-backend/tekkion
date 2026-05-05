package com.tekkion.chess.domain.service;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Game;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.MoveType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;
import com.tekkion.chess.domain.model.pieces.Piece;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MoveValidationService {

    private final CheckDetectionService checkDetectionService;

    public MoveValidationService(CheckDetectionService checkDetectionService) {
        this.checkDetectionService = checkDetectionService;
    }

    public Move validateAndResolveMove(Game game, Move move) {
        Board board = game.getBoard();
        Player currentPlayer = game.getCurrentPlayer();

        if (board.isEmpty(move.from())) return null;

        Piece piece = board.getPiece(move.from());
        if (piece.getColor() != currentPlayer) return null;

        List<Move> pseudoLegalMoves = piece.getPseudoLegalMoves(board, move.from());
        Move matchedMove = null;
        for (Move pm : pseudoLegalMoves) {
            if (pm.to().equals(move.to())) {
                if (pm.type() == MoveType.PROMOTION) {
                    if (pm.promotionPiece() == move.promotionPiece()) {
                        matchedMove = pm;
                        break;
                    }
                } else {
                    matchedMove = pm;
                    break;
                }
            }
        }

        if (matchedMove == null) return null;

        if (matchedMove.type() == MoveType.CASTLE_KINGSIDE || matchedMove.type() == MoveType.CASTLE_QUEENSIDE) {
            if (checkDetectionService.isKingInCheck(board, currentPlayer)) return null;
            
            int row = move.from().row();
            int direction = matchedMove.type() == MoveType.CASTLE_KINGSIDE ? 1 : -1;
            
            Board copy1 = board.copy();
            copy1.movePiece(move.from(), new Position(row, move.from().col() + direction));
            if (checkDetectionService.isKingInCheck(copy1, currentPlayer)) return null;
            
            Board copy2 = board.copy();
            copy2.movePiece(move.from(), new Position(row, move.from().col() + 2 * direction));
            if (checkDetectionService.isKingInCheck(copy2, currentPlayer)) return null;
            
            return matchedMove;
        }

        Board copy = board.copy();
        applyMoveSimulation(copy, matchedMove);
        
        if (checkDetectionService.isKingInCheck(copy, currentPlayer)) {
            return null;
        }

        return matchedMove;
    }

    public boolean isValidMove(Game game, Move move) {
        return validateAndResolveMove(game, move) != null;
    }

    public List<Move> getLegalMoves(Game game, Position from) {
        List<Move> legalMoves = new ArrayList<>();
        Board board = game.getBoard();
        if (board.isEmpty(from)) return legalMoves;
        if (board.getPiece(from).getColor() != game.getCurrentPlayer()) return legalMoves;
        
        Piece piece = board.getPiece(from);
        List<Move> pseudoLegalMoves = piece.getPseudoLegalMoves(board, from);
        for (Move move : pseudoLegalMoves) {
            if (isValidMove(game, move)) {
                legalMoves.add(move);
            }
        }
        return legalMoves;
    }

    private void applyMoveSimulation(Board board, Move move) {
        if (move.type() == MoveType.EN_PASSANT) {
            Position epTarget = board.getEnPassantTarget();
            if (epTarget != null) {
                int capturedRow = move.from().row();
                int capturedCol = move.to().col();
                board.removePiece(new Position(capturedRow, capturedCol));
            }
        }
        
        board.movePiece(move.from(), move.to());
        
        if (move.type() == MoveType.PROMOTION && move.promotionPiece() != null) {
            Player color = board.getPiece(move.to()).getColor();
            Piece newPiece = switch (move.promotionPiece()) {
                case QUEEN -> new com.tekkion.chess.domain.model.pieces.Queen(color);
                case ROOK -> new com.tekkion.chess.domain.model.pieces.Rook(color);
                case BISHOP -> new com.tekkion.chess.domain.model.pieces.Bishop(color);
                case KNIGHT -> new com.tekkion.chess.domain.model.pieces.Knight(color);
                default -> throw new IllegalStateException("Invalid promotion piece");
            };
            board.setPiece(move.to(), newPiece);
        }
    }
}
