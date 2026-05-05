import { GameResponse, LegalMovesResponse, MoveRequest } from '../types/chess';

const API_BASE = 'http://localhost:8080/api/games';

export const createGame = async (): Promise<GameResponse> => {
    const res = await fetch(API_BASE, { method: 'POST' });
    if (!res.ok) throw new Error('Failed to create game');
    return res.json();
};

export const getGame = async (gameId: string): Promise<GameResponse> => {
    const res = await fetch(`${API_BASE}/${gameId}`);
    if (!res.ok) throw new Error('Failed to fetch game');
    return res.json();
};

export const submitMove = async (gameId: string, move: MoveRequest): Promise<GameResponse> => {
    const res = await fetch(`${API_BASE}/${gameId}/moves`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(move),
    });
    if (!res.ok) throw new Error('Invalid move');
    return res.json();
};

export const getLegalMoves = async (gameId: string, from: string): Promise<LegalMovesResponse> => {
    const res = await fetch(`${API_BASE}/${gameId}/legal-moves?from=${from}`);
    if (!res.ok) throw new Error('Failed to fetch legal moves');
    return res.json();
};

export const undoMove = async (gameId: string): Promise<GameResponse> => {
    const res = await fetch(`${API_BASE}/${gameId}/undo`, { method: 'POST' });
    if (!res.ok) throw new Error('Failed to undo move');
    return res.json();
};
