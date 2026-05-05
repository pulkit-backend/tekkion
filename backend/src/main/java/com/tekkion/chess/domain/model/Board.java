package com.tekkion.chess.domain.model;

import com.tekkion.chess.domain.model.pieces.Piece;

public class Board {
    private final Piece[][] grid;
    private Position enPassantTarget;

    public Board() {
        this.grid = new Piece[8][8];
    }

    private Board(Piece[][] grid, Position enPassantTarget) {
        this.grid = grid;
        this.enPassantTarget = enPassantTarget;
    }

    public Piece getPiece(int row, int col) {
        return grid[row][col];
    }

    public Piece getPiece(Position pos) {
        return grid[pos.row()][pos.col()];
    }

    public void setPiece(Position pos, Piece piece) {
        grid[pos.row()][pos.col()] = piece;
    }

    public void removePiece(Position pos) {
        grid[pos.row()][pos.col()] = null;
    }

    public void movePiece(Position from, Position to) {
        Piece piece = getPiece(from);
        setPiece(to, piece);
        removePiece(from);
        if (piece != null) {
            piece.setHasMoved(true);
        }
    }

    public Position getEnPassantTarget() {
        return enPassantTarget;
    }

    public void setEnPassantTarget(Position enPassantTarget) {
        this.enPassantTarget = enPassantTarget;
    }

    public boolean isEmpty(Position pos) {
        return getPiece(pos) == null;
    }

    public boolean isEnemyPiece(Position pos, Player player) {
        Piece piece = getPiece(pos);
        return piece != null && piece.getColor() != player;
    }

    public boolean isFriendlyPiece(Position pos, Player player) {
        Piece piece = getPiece(pos);
        return piece != null && piece.getColor() == player;
    }

    public Board copy() {
        Piece[][] copiedGrid = new Piece[8][8];
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (this.grid[r][c] != null) {
                    copiedGrid[r][c] = this.grid[r][c].copy();
                }
            }
        }
        return new Board(copiedGrid, this.enPassantTarget);
    }
}
