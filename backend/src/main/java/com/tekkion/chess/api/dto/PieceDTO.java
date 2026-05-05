package com.tekkion.chess.api.dto;

import com.tekkion.chess.domain.model.PieceType;
import com.tekkion.chess.domain.model.Player;

public record PieceDTO(
        String position,
        Player color,
        PieceType type
) {}
