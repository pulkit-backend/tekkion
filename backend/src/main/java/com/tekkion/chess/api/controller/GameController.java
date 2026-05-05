package com.tekkion.chess.api.controller;

import com.tekkion.chess.api.dto.GameResponse;
import com.tekkion.chess.api.dto.LegalMovesResponse;
import com.tekkion.chess.api.dto.MoveRequest;
import com.tekkion.chess.api.dto.PieceDTO;
import com.tekkion.chess.api.mapper.PositionMapper;
import com.tekkion.chess.domain.model.Game;
import com.tekkion.chess.domain.model.Move;
import com.tekkion.chess.domain.model.Position;
import com.tekkion.chess.domain.model.pieces.Piece;
import com.tekkion.chess.domain.service.GameService;
import com.tekkion.chess.domain.service.MoveValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;
    private final MoveValidationService moveValidationService;

    public GameController(GameService gameService, MoveValidationService moveValidationService) {
        this.gameService = gameService;
        this.moveValidationService = moveValidationService;
    }

    @PostMapping
    public ResponseEntity<GameResponse> createGame() {
        Game game = gameService.createGame();
        return ResponseEntity.ok(toGameResponse(game));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameResponse> getGame(@PathVariable String id) {
        Game game = gameService.getGame(id);
        if (game == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toGameResponse(game));
    }

    @PostMapping("/{id}/moves")
    public ResponseEntity<GameResponse> makeMove(@PathVariable String id, @RequestBody MoveRequest request) {
        try {
            Position from = PositionMapper.toPosition(request.from());
            Position to = PositionMapper.toPosition(request.to());
            
            Move move = new Move(from, to, null, request.promotionPiece());
            
            Game game = gameService.applyMove(id, move);
            return ResponseEntity.ok(toGameResponse(game));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{id}/undo")
    public ResponseEntity<GameResponse> undoMove(@PathVariable String id) {
        try {
            Game game = gameService.undoMove(id);
            return ResponseEntity.ok(toGameResponse(game));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{id}/legal-moves")
    public ResponseEntity<LegalMovesResponse> getLegalMoves(@PathVariable String id, @RequestParam String from) {
        Game game = gameService.getGame(id);
        if (game == null) {
            return ResponseEntity.notFound().build();
        }
        try {
            Position fromPos = PositionMapper.toPosition(from);
            List<Move> legalMoves = moveValidationService.getLegalMoves(game, fromPos);
            
            List<String> validDestinations = legalMoves.stream()
                    .map(m -> PositionMapper.toAlgebraic(m.to()))
                    .toList();
            
            return ResponseEntity.ok(new LegalMovesResponse(validDestinations));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private GameResponse toGameResponse(Game game) {
        List<PieceDTO> boardDto = new ArrayList<>();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = game.getBoard().getPiece(row, col);
                if (piece != null) {
                    boardDto.add(new PieceDTO(
                            PositionMapper.toAlgebraic(new Position(row, col)),
                            piece.getColor(),
                            piece.getType()
                    ));
                }
            }
        }
        return new GameResponse(game.getId(), game.getCurrentPlayer(), game.getState(), boardDto);
    }
}
