import React from 'react';
import { PieceType } from '../types/chess';

interface Props {
    onSelect: (piece: PieceType) => void;
}

export const PromotionModal: React.FC<Props> = ({ onSelect }) => {
    const options: PieceType[] = ['QUEEN', 'ROOK', 'BISHOP', 'KNIGHT'];

    return (
        <div style={{
            position: 'absolute', top: 0, left: 0, right: 0, bottom: 0,
            backgroundColor: 'rgba(0,0,0,0.5)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            zIndex: 10
        }}>
            <div style={{ background: 'white', padding: '20px', borderRadius: '8px', textAlign: 'center' }}>
                <h3 style={{color: '#000', marginBottom: '10px'}}>Promote Pawn To:</h3>
                <div style={{ display: 'flex', gap: '10px', justifyContent: 'center' }}>
                    {options.map(opt => (
                        <button key={opt} onClick={() => onSelect(opt)} style={{ padding: '10px', cursor: 'pointer', background: '#e0e0e0', border: '1px solid #999', borderRadius: '4px' }}>
                            {opt}
                        </button>
                    ))}
                </div>
            </div>
        </div>
    );
};
