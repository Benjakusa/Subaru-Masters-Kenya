import React, { useId, useState } from 'react';

export function FloatingInput({
  label,
  value,
  onChange,
  type = 'text',
  placeholder = '',
  rows = 1,
  asTextarea = false,
  asSelect = false,
  required = false,
  hasError = false,
  autoComplete,
  name,
  className = '',
  style,
  children
}) {
  const [isFocused, setIsFocused] = useState(false);
  const inputId = useId();
  const hasValue = value !== undefined && value !== null && String(value).length > 0;
  // Selects and native date inputs always render displayed value/mask text, so keep label raised to prevent overlap.
  const isFloating = isFocused || hasValue || asSelect || type === 'date';

  const wrapperClasses = [
    'floating-input',
    isFocused ? 'is-focused' : '',
    isFloating ? 'is-floating' : '',
    asTextarea ? 'is-textarea' : '',
    hasError ? 'has-error' : '',
    className
  ]
    .filter(Boolean)
    .join(' ');

  return (
    <div className={wrapperClasses} style={style}>
      <label htmlFor={inputId} className="floating-input-label">
        {label}
        {required ? ' *' : ''}
      </label>

      {asTextarea ? (
        <textarea
          id={inputId}
          name={name}
          rows={rows}
          value={value}
          onChange={onChange}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          placeholder={isFloating ? placeholder : ''}
          className="floating-input-control"
          style={{ resize: 'vertical' }}
        />
      ) : asSelect ? (
        <select
          id={inputId}
          name={name}
          value={value}
          onChange={onChange}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          className="floating-input-control"
        >
          {children}
        </select>
      ) : (
        <input
          id={inputId}
          name={name}
          type={type}
          value={value}
          onChange={onChange}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          placeholder={isFloating ? placeholder : ''}
          autoComplete={autoComplete}
          className="floating-input-control"
        />
      )}

      <span className="floating-input-line" aria-hidden="true" />
    </div>
  );
}
