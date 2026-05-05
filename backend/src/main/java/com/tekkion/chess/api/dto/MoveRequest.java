package com.tekkion.chess.api.dto;

import com.tekkion.chess.domain.model.PieceType;

public record MoveRequest(
        String from,
        String to,
        PieceType promotionPiece
) {}
