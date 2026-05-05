package com.tekkion.chess.domain.pieces;

import com.tekkion.chess.domain.model.*;
import com.tekkion.chess.domain.model.pieces.King;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KingTest {

    @Test
    void testKingMovement() {
        Board board = new Board();
        King king = new King(Player.WHITE);
        Position start = new Position(4, 4);
        board.setPiece(start, king);
        
        List<Move> moves = king.getPseudoLegalMoves(board, start);
        
        assertEquals(8, moves.size()); // Empty board, can move all 8 directions
    }
}