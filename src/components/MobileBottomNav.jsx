import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { buildWhatsAppUrl } from '../utils/helpers';
import { WhatsAppVectorIcon } from './Navbar';

export function MobileBottomNav() {
  const location = useLocation();
  const { siteData } = useSite();
  const site = siteData.site;
  const waUrl = buildWhatsAppUrl(site.whatsapp, site.greeting);

  const tabs = [
    { path: '/', label: 'Home', icon: '🏠' },
    { path: '/services', label: 'Services', icon: '🔧' },
    { path: '/parts', label: 'Parts', icon: '⚙️' },
    { path: '/contact', label: 'Book', icon: '📅' }
  ];

  return (
    <div className="mobile-bottom-nav" style={{
      position: 'fixed',
      bottom: 0,
      left: 0,
      right: 0,
      zIndex: 998,
      background: 'var(--black)',
      borderTop: '1px solid var(--white-12)',
      display: 'none',
      justifyContent: 'space-around',
      alignItems: 'center',
      padding: '8px 4px',
      boxShadow: '0 -4px 20px rgba(17, 17, 17, 0.3)'
    }}>
      {tabs.map(tab => {
        const active = location.pathname === tab.path;
        return (
          <Link
            key={tab.path}
            to={tab.path}
            style={{
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              color: active ? 'var(--red)' : 'var(--white-75)',
              fontSize: '11px',
              fontFamily: 'var(--font-heading)',
              textTransform: 'uppercase',
              letterSpacing: '0.5px',
              padding: '6px 10px'
            }}
          >
            <span style={{ fontSize: '18px', marginBottom: '2px' }}>{tab.icon}</span>
            <span>{tab.label}</span>
          </Link>
        );
      })}

      <a
        href={waUrl}
        target="_blank"
        rel="noopener noreferrer"
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          color: '#25D366',
          fontSize: '11px',
          fontFamily: 'var(--font-heading)',
          textTransform: 'uppercase',
          letterSpacing: '0.5px',
          padding: '6px 10px'
        }}
      >
        <span style={{ fontSize: '18px', marginBottom: '2px', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <WhatsAppVectorIcon tint="#25D366" size={18} />
        </span>
        <span>Chat</span>
      </a>

      <style>{`
        @media (max-width: 900px) {
          .mobile-bottom-nav { display: flex !important; }
          body { padding-bottom: 70px; }
        }
      `}</style>
    </div>
  );
}
