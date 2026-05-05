package com.tekkion.chess.domain.model.pieces;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.MoveType;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece {

    private static final int[][] MOVES = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    public King(Player color) {
        super(color, PieceType.KING);
    }

    private King(Player color, boolean hasMoved) {
        super(color, PieceType.KING);
        this.hasMoved = hasMoved;
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position currentPosition) {
        List<Move> moves = new ArrayList<>();
        int row = currentPosition.row();
        int col = currentPosition.col();

        // 1. Normal moves
        for (int[] m : MOVES) {
            int newRow = row + m[0];
            int newCol = col + m[1];

            if (newRow >= 0 && newRow <= 7 && newCol >= 0 && newCol <= 7) {
                Position target = new Position(newRow, newCol);
                if (!board.isFriendlyPiece(target, color)) {
                    moves.add(new Move(currentPosition, target));
                }
            }
        }

        // 2. Castling (pseudo-legal: king and rook haven't moved, path is empty)
        // MoveValidationService will later verify squares are not under attack.
        if (!hasMoved) {
            // Kingside (e1/e8 to g1/g8)
            if (board.isEmpty(new Position(row, col + 1)) && board.isEmpty(new Position(row, col + 2))) {
                Piece kingsideRook = board.getPiece(new Position(row, 7));
                if (kingsideRook != null && kingsideRook.getType() == PieceType.ROOK && !kingsideRook.hasMoved()) {
                    moves.add(new Move(currentPosition, new Position(row, col + 2), MoveType.CASTLE_KINGSIDE, null));
                }
            }
            // Queenside (e1/e8 to c1/c8)
            if (board.isEmpty(new Position(row, col - 1)) && board.isEmpty(new Position(row, col - 2)) && board.isEmpty(new Position(row, col - 3))) {
                Piece queensideRook = board.getPiece(new Position(row, 0));
                if (queensideRook != null && queensideRook.getType() == PieceType.ROOK && !queensideRook.hasMoved()) {
                    moves.add(new Move(currentPosition, new Position(row, col - 2), MoveType.CASTLE_QUEENSIDE, null));
                }
            }
        }

        return moves;
    }

    @Override
    public Piece copy() {
        return new King(color, hasMoved);
    }
}
