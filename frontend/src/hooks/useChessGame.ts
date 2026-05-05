import { useState, useCallback, useEffect } from 'react';
import { GameResponse, PieceType } from '../types/chess';
import * as api from '../lib/api';

export function useChessGame() {
    const [game, setGame] = useState<GameResponse | null>(null);
    const [selectedSquare, setSelectedSquare] = useState<string | null>(null);
    const [legalMoves, setLegalMoves] = useState<string[]>([]);
    const [pendingPromotion, setPendingPromotion] = useState<{from: string, to: string} | null>(null);
    const [error, setError] = useState<string | null>(null);

    const initializeGame = useCallback(async () => {
        try {
            const newGame = await api.createGame();
            setGame(newGame);
            setSelectedSquare(null);
            setLegalMoves([]);
            setError(null);
        } catch (e) {
            setError('Failed to start a new game.');
        }
    }, []);

    useEffect(() => {
        initializeGame();
    }, [initializeGame]);

    const handleSquareClick = async (square: string) => {
        if (!game) return;
        if (game.gameState === 'CHECKMATE' || game.gameState === 'STALEMATE') return;

        if (pendingPromotion) return;

        if (selectedSquare && legalMoves.includes(square)) {
            const piece = game.board.find(p => p.position === selectedSquare);
            if (piece?.type === 'PAWN' && (square[1] === '1' || square[1] === '8')) {
                setPendingPromotion({ from: selectedSquare, to: square });
                return;
            }

            executeMove(selectedSquare, square);
            return;
        }

        const piece = game.board.find(p => p.position === square);
        if (piece && piece.color === game.currentPlayer) {
            setSelectedSquare(square);
            try {
                const res = await api.getLegalMoves(game.gameId, square);
                setLegalMoves(res.validDestinations);
            } catch (e) {
                setLegalMoves([]);
            }
            return;
        }

        setSelectedSquare(null);
        setLegalMoves([]);
    };

    const executeMove = async (from: string, to: string, promotionPiece?: PieceType) => {
        if (!game) return;
        try {
            const updatedGame = await api.submitMove(game.gameId, { from, to, promotionPiece });
            setGame(updatedGame);
            setSelectedSquare(null);
            setLegalMoves([]);
            setPendingPromotion(null);
            setError(null);
        } catch (e) {
            setError('Invalid move submitted.');
        }
    };

    const handlePromotionSelect = (piece: PieceType) => {
        if (pendingPromotion) {
            executeMove(pendingPromotion.from, pendingPromotion.to, piece);
        }
    };

    const handleUndo = async () => {
        if (!game) return;
        try {
            const updatedGame = await api.undoMove(game.gameId);
            setGame(updatedGame);
            setSelectedSquare(null);
            setLegalMoves([]);
            setPendingPromotion(null);
            setError(null);
        } catch (e) {
            setError('Cannot undo any further.');
        }
    };

    return {
        game,
        selectedSquare,
        legalMoves,
        pendingPromotion,
        error,
        handleSquareClick,
        handlePromotionSelect,
        handleUndo,
        initializeGame
    };
}
