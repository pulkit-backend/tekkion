import React from 'react';
import { Square } from './Square';
import { ChessPiece } from './ChessPiece';
import { GameResponse } from '../types/chess';

interface Props {
    game: GameResponse;
    selectedSquare: string | null;
    legalMoves: string[];
    onSquareClick: (square: string) => void;
}

export const Board: React.FC<Props> = ({ game, selectedSquare, legalMoves, onSquareClick }) => {
    const files = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'];
    const ranks = ['8', '7', '6', '5', '4', '3', '2', '1'];

    return (
        <div style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(8, 60px)', 
            gridTemplateRows: 'repeat(8, 60px)',
            border: '2px solid #333'
        }}>
            {ranks.map((rank, rowIndex) => 
                files.map((file, colIndex) => {
                    const position = `${file}${rank}`;
                    const isLight = (rowIndex + colIndex) % 2 === 0;
                    
                    const piece = game.board.find(p => p.position === position);
                    const isSelected = selectedSquare === position;
                    const isLegal = legalMoves.includes(position);

                    return (
                        <Square 
                            key={position}
                            color={isLight ? 'light' : 'dark'}
                            isSelected={isSelected}
                            isLegalMove={isLegal}
                            onClick={() => onSquareClick(position)}
                        >
                            {piece && <ChessPiece type={piece.type} color={piece.color} />}
                        </Square>
                    );
                })
            )}
        </div>
    );
};
