package com.tekkion.chess.domain.service;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;
import com.tekkion.chess.domain.model.pieces.Piece;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CheckDetectionService {

    public boolean isKingInCheck(Board board, Player player) {
        Position kingPosition = findKing(board, player);
        if (kingPosition == null) {
            return false;
        }

        Player opponent = player.opponent();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position currentPos = new Position(row, col);
                Piece piece = board.getPiece(currentPos);
                if (piece != null && piece.getColor() == opponent) {
                    List<Move> pseudoLegalMoves = piece.getPseudoLegalMoves(board, currentPos);
                    for (Move move : pseudoLegalMoves) {
                        if (move.to().equals(kingPosition)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private Position findKing(Board board, Player player) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getType() == PieceType.KING && piece.getColor() == player) {
                    return new Position(row, col);
                }
            }
        }
        return null;
    }
}
