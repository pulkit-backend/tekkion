package com.tekkion.chess.api.dto;

import java.util.List;

public record LegalMovesResponse(
        List<String> validDestinations
) {}
