package com.tekkion.chess.api.dto;

import com.tekkion.chess.domain.model.GameState;
import com.tekkion.chess.domain.model.Player;

import java.util.List;

public record GameResponse(
        String gameId,
        Player currentPlayer,
        GameState gameState,
        List<PieceDTO> board
) {}
