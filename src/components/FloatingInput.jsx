import React, { useState } from 'react';

export function FloatingInput({ label, value, onChange, type = "text", placeholder = "", rows = 1, asTextarea = false, asSelect = false, required = false, children }) {
  const [isFocused, setIsFocused] = useState(false);
  const hasValue = value !== undefined && value !== null && String(value).trim().length > 0;
  const isFloating = isFocused || hasValue;

  return (
    <div style={{
      position: 'relative',
      background: 'var(--white)',
      borderRadius: '8px',
      boxShadow: '0 4px 16px rgba(17, 17, 17, 0.08)',
      padding: '16px 14px 10px 14px',
      marginBottom: '16px',
      transition: 'all 0.2s ease',
      border: isFocused ? '1px solid var(--black)' : '1px solid transparent'
    }}>
      <label style={{
        position: 'absolute',
        left: '14px',
        top: isFloating ? '-10px' : '18px',
        fontSize: isFloating ? '11px' : '14px',
        fontFamily: 'var(--font-heading)',
        color: isFloating ? 'var(--red)' : 'var(--black-50)',
        background: 'var(--white)',
        padding: '0 4px',
        transition: 'all 0.2s ease',
        pointerEvents: 'none',
        textTransform: 'uppercase',
        fontWeight: 600,
        letterSpacing: '0.5px',
        zIndex: 2
      }}>
        {label} {required && '*'}
      </label>

      {asTextarea ? (
        <textarea
          rows={rows}
          value={value}
          onChange={onChange}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          placeholder={isFloating ? placeholder : ''}
          style={{
            width: '100%',
            background: 'transparent',
            color: 'var(--black)',
            fontSize: '14px',
            fontFamily: 'var(--font-body)',
            resize: 'vertical',
            paddingTop: '4px'
          }}
        />
      ) : asSelect ? (
        <select
          value={value}
          onChange={onChange}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          style={{
            width: '100%',
            background: 'transparent',
            color: 'var(--black)',
            fontSize: '14px',
            fontFamily: 'var(--font-body)',
            paddingTop: '4px'
          }}
        >
          {children}
        </select>
      ) : (
        <input
          type={type}
          value={value}
          onChange={onChange}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          placeholder={isFloating ? placeholder : ''}
          style={{
            width: '100%',
            background: 'transparent',
            color: 'var(--black)',
            fontSize: '14px',
            fontFamily: 'var(--font-body)',
            paddingTop: '4px'
          }}
        />
      )}

      {/* Very thin line on input when active */}
      <div style={{
        position: 'absolute',
        bottom: 0,
        left: '14px',
        right: '14px',
        height: isFocused ? '1px' : '0px',
        background: 'var(--red)',
        transition: 'height 0.2s ease'
      }} />
    </div>
  );
}
