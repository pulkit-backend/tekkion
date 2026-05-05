package com.tekkion.chess.domain.model;

public record Move(
        Position from,
        Position to,
        MoveType type,
        PieceType promotionPiece
) {
    public Move {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Move from and to positions cannot be null.");
        }
        if (type == null) {
            type = MoveType.NORMAL;
        }
        if (type == MoveType.PROMOTION && promotionPiece == null) {
            throw new IllegalArgumentException("Promotion piece must be specified for a PROMOTION move.");
        }
    }

    // Convenience constructor for normal moves
    public Move(Position from, Position to) {
        this(from, to, MoveType.NORMAL, null);
    }
}
