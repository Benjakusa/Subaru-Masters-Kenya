import React from 'react';
import { useSite } from '../context/SiteContext';

export function Toast() {
  const { toastMessage } = useSite();

  if (!toastMessage) return null;

  return (
    <div style={{
      position: 'fixed',
      bottom: '30px',
      left: '50%',
      transform: 'translateX(-50%)',
      zIndex: 2000,
      background: 'var(--black)',
      color: 'var(--white)',
      padding: '12px 24px',
      borderRadius: '4px',
      boxShadow: 'var(--sh-lg)',
      fontFamily: 'var(--font-heading)',
      fontSize: '14px',
      letterSpacing: '0.5px',
      borderLeft: '4px solid var(--red)'
    }}>
      {toastMessage}
    </div>
  );
}
