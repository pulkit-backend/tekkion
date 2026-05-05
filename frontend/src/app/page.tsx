'use client';

import { useChessGame } from '../hooks/useChessGame';
import { Board } from '../components/Board';
import { PromotionModal } from '../components/PromotionModal';
import { GameStatus } from '../components/GameStatus';

export default function Home() {
    const { 
        game, selectedSquare, legalMoves, pendingPromotion, error, 
        handleSquareClick, handlePromotionSelect, handleUndo, initializeGame 
    } = useChessGame();

    if (!game) return (
        <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', backgroundColor: '#2f3542', color: '#fff' }}>
            <h2>Loading Game...</h2>
        </div>
    );

    return (
        <main style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', backgroundColor: '#2f3542', color: '#fff' }}>
            <div style={{ position: 'relative', background: '#fff', padding: '30px', borderRadius: '12px', boxShadow: '0 4px 15px rgba(0,0,0,0.5)', color: '#000' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                    <h2 style={{ margin: 0 }}>Turn: <span style={{ color: game.currentPlayer === 'WHITE' ? '#d35400' : '#2c3e50' }}>{game.currentPlayer}</span></h2>
                    <div style={{ display: 'flex', gap: '10px' }}>
                        <button 
                            onClick={handleUndo} 
                            style={{ padding: '8px 16px', cursor: 'pointer', background: '#95a5a6', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}
                        >
                            Undo
                        </button>
                        <button 
                            onClick={initializeGame} 
                            style={{ padding: '8px 16px', cursor: 'pointer', background: '#3498db', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 'bold' }}
                        >
                            New Game
                        </button>
                    </div>
                </div>
                
                <div style={{ position: 'relative' }}>
                    <Board 
                        game={game} 
                        selectedSquare={selectedSquare} 
                        legalMoves={legalMoves} 
                        onSquareClick={handleSquareClick} 
                    />
                    {pendingPromotion && <PromotionModal onSelect={handlePromotionSelect} />}
                </div>
                
                <GameStatus game={game} />
                
                {error && <div style={{ color: '#e74c3c', marginTop: '15px', fontWeight: 'bold', textAlign: 'center' }}>{error}</div>}
            </div>
        </main>
    );
}
