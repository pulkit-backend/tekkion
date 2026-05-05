package com.tekkion.chess.domain.service;

import com.tekkion.chess.domain.model.*;
import com.tekkion.chess.domain.model.pieces.Piece;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {

    private GameService gameService;

    @BeforeEach
    void setUp() {
        CheckDetectionService checkDetectionService = new CheckDetectionService();
        MoveValidationService moveValidationService = new MoveValidationService(checkDetectionService);
        gameService = new GameService(moveValidationService, checkDetectionService);
    }

    @Test
    void testCreateGame_InitializesBoardCorrectly() {
        Game game = gameService.createGame();
        
        assertNotNull(game.getId());
        assertEquals(Player.WHITE, game.getCurrentPlayer());
        assertEquals(GameState.ONGOING, game.getState());
        
        Board board = game.getBoard();
        // Check white pawn
        Piece whitePawn = board.getPiece(new Position(1, 0));
        assertNotNull(whitePawn);
        assertEquals(PieceType.PAWN, whitePawn.getType());
        assertEquals(Player.WHITE, whitePawn.getColor());
        
        // Check black king
        Piece blackKing = board.getPiece(new Position(7, 4));
        assertNotNull(blackKing);
        assertEquals(PieceType.KING, blackKing.getType());
        assertEquals(Player.BLACK, blackKing.getColor());
    }

    @Test
    void testApplyMove_ValidMoveChangesPlayerTurn() {
        Game game = gameService.createGame();
        String id = game.getId();
        
        // e2 to e4
        Move move = new Move(new Position(1, 4), new Position(3, 4));
        Game updatedGame = gameService.applyMove(id, move);
        
        assertEquals(Player.BLACK, updatedGame.getCurrentPlayer());
        assertNull(updatedGame.getBoard().getPiece(new Position(1, 4)));
        assertNotNull(updatedGame.getBoard().getPiece(new Position(3, 4)));
        assertEquals(1, updatedGame.getMoveHistory().size());
        assertEquals(1, updatedGame.getBoardHistory().size());
    }

    @Test
    void testApplyMove_InvalidMoveThrowsException() {
        Game game = gameService.createGame();
        String id = game.getId();
        
        // e2 to e5 (illegal for pawn)
        Move move = new Move(new Position(1, 4), new Position(4, 4));
        
        assertThrows(IllegalArgumentException.class, () -> gameService.applyMove(id, move));
    }

    @Test
    void testUndoMove_RevertsBoardAndPlayer() {
        Game game = gameService.createGame();
        String id = game.getId();
        
        // e2 to e4
        Move move = new Move(new Position(1, 4), new Position(3, 4));
        gameService.applyMove(id, move);
        
        assertEquals(Player.BLACK, game.getCurrentPlayer());
        
        // Undo
        Game revertedGame = gameService.undoMove(id);
        
        assertEquals(Player.WHITE, revertedGame.getCurrentPlayer());
        assertEquals(0, revertedGame.getMoveHistory().size());
        assertNotNull(revertedGame.getBoard().getPiece(new Position(1, 4))); // e2 pawn is back
        assertNull(revertedGame.getBoard().getPiece(new Position(3, 4)));    // e4 is empty again
    }

    @Test
    void testFoolsMate_CheckmateDetection() {
        Game game = gameService.createGame();
        String id = game.getId();
        
        // 1. f3 e5
        gameService.applyMove(id, new Move(new Position(1, 5), new Position(2, 5)));
        gameService.applyMove(id, new Move(new Position(6, 4), new Position(4, 4)));
        
        // 2. g4 Qh4#
        gameService.applyMove(id, new Move(new Position(1, 6), new Position(3, 6)));
        gameService.applyMove(id, new Move(new Position(7, 3), new Position(3, 7))); // Queen to h4
        
        assertEquals(GameState.CHECKMATE, game.getState());
    }
}