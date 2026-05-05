package com.tekkion.chess.domain.service;

import com.tekkion.chess.domain.model.*;
import com.tekkion.chess.domain.model.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CheckDetectionServiceTest {

    private CheckDetectionService checkDetectionService;
    private Board board;

    @BeforeEach
    void setUp() {
        checkDetectionService = new CheckDetectionService();
        board = new Board();
    }

    @Test
    void testIsKingInCheck_True() {
        // Setup King and attacking Rook
        board.setPiece(new Position(4, 4), new King(Player.WHITE));
        board.setPiece(new Position(4, 7), new Rook(Player.BLACK));
        
        assertTrue(checkDetectionService.isKingInCheck(board, Player.WHITE));
    }

    @Test
    void testIsKingInCheck_False_WhenBlocked() {
        board.setPiece(new Position(4, 4), new King(Player.WHITE));
        board.setPiece(new Position(4, 5), new Pawn(Player.WHITE)); // Blocker
        board.setPiece(new Position(4, 7), new Rook(Player.BLACK));
        
        assertFalse(checkDetectionService.isKingInCheck(board, Player.WHITE));
    }
}