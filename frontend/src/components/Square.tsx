import React from 'react';

interface Props {
    color: 'light' | 'dark';
    isSelected: boolean;
    isLegalMove: boolean;
    onClick: () => void;
    children: React.ReactNode;
}

export const Square: React.FC<Props> = ({ color, isSelected, isLegalMove, onClick, children }) => {
    const bgColor = color === 'light' ? '#f0d9b5' : '#b58863';
    
    let overlay = null;
    if (isSelected) {
        overlay = <div style={{ position: 'absolute', inset: 0, backgroundColor: 'rgba(255, 255, 0, 0.4)' }} />;
    } else if (isLegalMove) {
        overlay = <div style={{ position: 'absolute', inset: 0, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <div style={{ width: '25%', height: '25%', borderRadius: '50%', backgroundColor: 'rgba(0,0,0,0.2)' }} />
        </div>;
    }

    return (
        <div 
            onClick={onClick}
            style={{ 
                width: '100%', 
                height: '100%', 
                backgroundColor: bgColor, 
                position: 'relative',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center'
            }}
        >
            {children}
            {overlay}
        </div>
    );
};
