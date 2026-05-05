package com.tekkion.chess.api.mapper;

import com.tekkion.chess.domain.model.Position;

public class PositionMapper {

    public static Position toPosition(String algebraic) {
        if (algebraic == null || algebraic.length() != 2) {
            throw new IllegalArgumentException("Invalid algebraic notation: " + algebraic);
        }
        char file = algebraic.toLowerCase().charAt(0);
        char rank = algebraic.charAt(1);

        int col = file - 'a';
        int row = rank - '1';

        return new Position(row, col);
    }

    public static String toAlgebraic(Position pos) {
        char file = (char) ('a' + pos.col());
        char rank = (char) ('1' + pos.row());
        return "" + file + rank;
    }
}
