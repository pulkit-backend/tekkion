package com.tekkion.chess.domain.model.pieces;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;

import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Bishop(Player color) {
        super(color, PieceType.BISHOP);
    }

    private Bishop(Player color, boolean hasMoved) {
        super(color, PieceType.BISHOP);
        this.hasMoved = hasMoved;
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position currentPosition) {
        List<Move> moves = new ArrayList<>();

        for (int[] d : DIRECTIONS) {
            int row = currentPosition.row() + d[0];
            int col = currentPosition.col() + d[1];

            while (row >= 0 && row <= 7 && col >= 0 && col <= 7) {
                Position target = new Position(row, col);
                if (board.isEmpty(target)) {
                    moves.add(new Move(currentPosition, target));
                } else {
                    if (board.isEnemyPiece(target, color)) {
                        moves.add(new Move(currentPosition, target));
                    }
                    break;
                }
                row += d[0];
                col += d[1];
            }
        }

        return moves;
    }

    @Override
    public Piece copy() {
        return new Bishop(color, hasMoved);
    }
}
