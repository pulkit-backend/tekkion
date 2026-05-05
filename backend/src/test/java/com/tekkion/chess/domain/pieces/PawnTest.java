package com.tekkion.chess.domain.pieces;

import com.tekkion.chess.domain.model.*;
import com.tekkion.chess.domain.model.pieces.Pawn;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PawnTest {

    @Test
    void testPawnInitialDoublePush() {
        Board board = new Board();
        Pawn pawn = new Pawn(Player.WHITE);
        Position start = new Position(1, 4);
        board.setPiece(start, pawn);
        
        List<Move> moves = pawn.getPseudoLegalMoves(board, start);
        
        assertEquals(2, moves.size()); // Can move 1 or 2 squares forward
        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Position(2, 4))));
        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Position(3, 4))));
    }
}