import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Icon } from './Icon';

export function MobileBottomNav() {
  const location = useLocation();
  const tabs = [
    { path: '/', label: 'Home', icon: 'home' },
    { path: '/services', label: 'Services', icon: 'wrench' },
    { path: '/parts', label: 'Parts', icon: 'package' },
    { path: '/about', label: 'About', icon: 'info' },
    { path: '/reviews', label: 'Reviews', icon: 'star' },
    { path: '/contact', label: 'Book', icon: 'calendar' }
  ];

  return (
    <nav className="mobile-bottom-nav" aria-label="Mobile navigation">
      {tabs.map(tab => {
        const active = tab.path === '/' ? location.pathname === '/' : location.pathname.startsWith(tab.path);
        return (
          <Link key={tab.path} to={tab.path} aria-current={active ? 'page' : undefined}>
            <Icon name={tab.icon} size={18} />
            <span>{tab.label}</span>
          </Link>
        );
      })}
    </nav>
  );
}
