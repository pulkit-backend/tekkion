package com.tekkion.chess.domain.model;

import java.util.Objects;

public record Position(int row, int col) {
    public Position {
        if (row < 0 || row > 7 || col < 0 || col > 7) {
            throw new IllegalArgumentException("Position must be within 8x8 board bounds (0-7). Given: row=" + row + ", col=" + col);
        }
    }
}
