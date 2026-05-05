export type Player = 'WHITE' | 'BLACK';
export type GameState = 'ONGOING' | 'CHECK' | 'CHECKMATE' | 'STALEMATE';
export type PieceType = 'KING' | 'QUEEN' | 'ROOK' | 'BISHOP' | 'KNIGHT' | 'PAWN';

export interface PieceDTO {
    position: string;
    color: Player;
    type: PieceType;
}

export interface GameResponse {
    gameId: string;
    currentPlayer: Player;
    gameState: GameState;
    board: PieceDTO[];
}

export interface MoveRequest {
    from: string;
    to: string;
    promotionPiece?: PieceType;
}

export interface LegalMovesResponse {
    validDestinations: string[];
}
