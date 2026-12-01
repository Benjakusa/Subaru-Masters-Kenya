import React from 'react';
import { useSite } from '../context/SiteContext';

export function Toast() {
  const { toastMessage } = useSite();

  return (
    <div
      className={`app-toast ${toastMessage ? 'is-visible' : ''}`}
      role="status"
      aria-live="polite"
      aria-hidden={!toastMessage}
    >
      {toastMessage || ''}
    </div>
  );
}
