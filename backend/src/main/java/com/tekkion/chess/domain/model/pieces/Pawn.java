package com.tekkion.chess.domain.model.pieces;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.MoveType;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(Player color) {
        super(color, PieceType.PAWN);
    }

    private Pawn(Player color, boolean hasMoved) {
        super(color, PieceType.PAWN);
        this.hasMoved = hasMoved;
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position currentPosition) {
        List<Move> moves = new ArrayList<>();
        int direction = (color == Player.WHITE) ? 1 : -1;
        int row = currentPosition.row();
        int col = currentPosition.col();

        // 1. Move forward 1
        int forward1 = row + direction;
        if (isValidRow(forward1) && board.isEmpty(new Position(forward1, col))) {
            addPawnMove(moves, currentPosition, new Position(forward1, col), MoveType.NORMAL);

            // 2. Move forward 2 (only if forward 1 is empty and hasn't moved)
            int forward2 = row + 2 * direction;
            if (!hasMoved && isValidRow(forward2) && board.isEmpty(new Position(forward2, col))) {
                moves.add(new Move(currentPosition, new Position(forward2, col), MoveType.NORMAL, null));
            }
        }

        // 3. Captures
        int[] captureCols = {col - 1, col + 1};
        for (int c : captureCols) {
            if (isValidCol(c) && isValidRow(forward1)) {
                Position target = new Position(forward1, c);
                // Normal capture
                if (board.isEnemyPiece(target, color)) {
                    addPawnMove(moves, currentPosition, target, MoveType.NORMAL);
                }
                // En Passant
                Position epTarget = board.getEnPassantTarget();
                if (epTarget != null && epTarget.row() == target.row() && epTarget.col() == target.col()) {
                    moves.add(new Move(currentPosition, target, MoveType.EN_PASSANT, null));
                }
            }
        }

        return moves;
    }

    private void addPawnMove(List<Move> moves, Position from, Position to, MoveType baseType) {
        // Check for promotion
        if (to.row() == 0 || to.row() == 7) {
            moves.add(new Move(from, to, MoveType.PROMOTION, PieceType.QUEEN));
            moves.add(new Move(from, to, MoveType.PROMOTION, PieceType.ROOK));
            moves.add(new Move(from, to, MoveType.PROMOTION, PieceType.BISHOP));
            moves.add(new Move(from, to, MoveType.PROMOTION, PieceType.KNIGHT));
        } else {
            moves.add(new Move(from, to, baseType, null));
        }
    }

    private boolean isValidRow(int row) { return row >= 0 && row <= 7; }
    private boolean isValidCol(int col) { return col >= 0 && col <= 7; }

    @Override
    public Piece copy() {
        return new Pawn(color, hasMoved);
    }
}
