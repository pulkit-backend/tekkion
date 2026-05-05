package com.tekkion.chess.domain.model.pieces;

import com.tekkion.chess.domain.model.Board;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;
import com.tekkion.chess.domain.model.Position;
import com.tekkion.chess.domain.model.Board;

import java.util.List;

public abstract class Piece {
    protected final Player color;
    protected final PieceType type;
    protected boolean hasMoved;

    public Piece(Player color, PieceType type) {
        this.color = color;
        this.type = type;
        this.hasMoved = false;
    }

    public Player getColor() { return color; }
    public PieceType getType() { return type; }
    public boolean hasMoved() { return hasMoved; }
    public void setHasMoved(boolean hasMoved) { this.hasMoved = hasMoved; }

    public abstract List<Move> getPseudoLegalMoves(Board board, Position currentPosition);
    
    public abstract Piece copy();
}
