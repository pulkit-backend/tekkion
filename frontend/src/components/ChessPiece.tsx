import React from 'react';
import { Player, PieceType } from '../types/chess';

interface Props {
    type: PieceType;
    color: Player;
}

const PIECE_SYMBOLS: Record<Player, Record<PieceType, string>> = {
    WHITE: {
        KING: '♔', QUEEN: '♕', ROOK: '♖', BISHOP: '♗', KNIGHT: '♘', PAWN: '♙'
    },
    BLACK: {
        KING: '♚', QUEEN: '♛', ROOK: '♜', BISHOP: '♝', KNIGHT: '♞', PAWN: '♟'
    }
};

export const ChessPiece: React.FC<Props> = ({ type, color }) => {
    return (
        <span style={{ fontSize: '3rem', lineHeight: 1, userSelect: 'none', cursor: 'pointer', color: color === 'WHITE' ? '#fff' : '#000', textShadow: '0px 0px 2px rgba(0,0,0,0.5)' }}>
            {PIECE_SYMBOLS[color][type]}
        </span>
    );
};
