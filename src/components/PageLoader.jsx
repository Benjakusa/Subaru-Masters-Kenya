import React, { useEffect, useState } from 'react';

export function PageLoader() {
  const [phase, setPhase] = useState('visible'); // 'visible' | 'fading' | 'done'

  useEffect(() => {
    const fadeTimer = setTimeout(() => setPhase('fading'), 4650);
    const doneTimer = setTimeout(() => setPhase('done'), 5000);
    return () => {
      clearTimeout(fadeTimer);
      clearTimeout(doneTimer);
    };
  }, []);

  if (phase === 'done') return null;

  return (
    <div
      className={`page-loader-overlay ${phase === 'fading' ? 'is-fading' : ''}`}
      role="status"
      aria-live="polite"
      aria-label="Loading Subaru Master Mechanics Kenya"
    >
      <div className="loader" />
    </div>
  );
}
