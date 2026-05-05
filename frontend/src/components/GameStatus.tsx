import React from 'react';
import { GameResponse } from '../types/chess';

interface Props {
    game: GameResponse;
}

export const GameStatus: React.FC<Props> = ({ game }) => {
    let message = '';
    if (game.gameState === 'CHECKMATE') {
        const winner = game.currentPlayer === 'WHITE' ? 'Black' : 'White';
        message = `Checkmate! ${winner} wins.`;
    } else if (game.gameState === 'STALEMATE') {
        message = 'Draw by Stalemate.';
    } else if (game.gameState === 'CHECK') {
        message = `${game.currentPlayer} is in CHECK!`;
    }

    if (!message) return null;

    return (
        <div style={{
            marginTop: '20px',
            padding: '15px',
            backgroundColor: game.gameState === 'CHECK' ? '#ffcccb' : '#d4edda',
            color: '#333',
            fontWeight: 'bold',
            borderRadius: '4px',
            textAlign: 'center',
            boxShadow: '0 2px 4px rgba(0,0,0,0.1)'
        }}>
            {message}
        </div>
    );
};
