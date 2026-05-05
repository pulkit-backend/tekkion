package com.tekkion.chess.domain.model.pieces;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;

import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {

    private static final int[][] MOVES = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Knight(Player color) {
        super(color, PieceType.KNIGHT);
    }

    private Knight(Player color, boolean hasMoved) {
        super(color, PieceType.KNIGHT);
        this.hasMoved = hasMoved;
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position currentPosition) {
        List<Move> moves = new ArrayList<>();
        int row = currentPosition.row();
        int col = currentPosition.col();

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
        return moves;
    }

    @Override
    public Piece copy() {
        return new Knight(color, hasMoved);
    }
}
