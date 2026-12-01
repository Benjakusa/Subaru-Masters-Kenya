import React, { useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { buildWhatsAppUrl } from '../utils/helpers';

export function WhatsAppVectorIcon({ tint = "#FFFFFF", size = 20 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
      <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z" stroke={tint} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
    </svg>
  );
}

export function Navbar() {
  const { siteData, isAdminAuthenticated } = useSite();
  const site = siteData.site;
  const location = useLocation();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const navLinks = [
    { path: "/", label: "Home" },
    { path: "/about", label: "About Us" },
    { path: "/services", label: "Services & FAQ" },
    { path: "/parts", label: "Spare Parts" },
    { path: "/reviews", label: "Reviews & Gallery" },
    { path: "/contact", label: "Contact & Booking" }
  ];

  const waUrl = buildWhatsAppUrl(site.whatsapp, site.greeting);

  return (
    <header style={{ position: 'sticky', top: 0, zIndex: 1000, background: 'var(--white)', boxShadow: 'var(--sh-md)' }}>
      {/* Top slim black info bar */}
      <div style={{ background: 'var(--black)', color: 'var(--white-75)', padding: '6px 20px', fontSize: '12px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <span>Academy Rd, Lang'ata (MQ73+368) • Mon–Sat 8:00 AM – 6:00 PM</span>
        <span style={{ color: 'var(--red)', fontWeight: 600 }}>{site.phone}</span>
      </div>

      {/* Main Nav Bar */}
      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '12px 20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Link to="/" style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          <div style={{ background: 'var(--red)', color: 'var(--white)', padding: '8px 14px', transform: 'skew(-10deg)', boxShadow: 'var(--sh-red)', fontFamily: 'var(--font-heading)', fontSize: '18px', fontWeight: 700, letterSpacing: '1px' }}>
            SMK
          </div>
          <div>
            <div style={{ fontFamily: 'var(--font-heading)', fontSize: '18px', fontWeight: 700, color: 'var(--black)', lineHeight: 1.1 }}>
              SUBARU MASTER
            </div>
            <div style={{ fontSize: '10px', color: 'var(--red)', fontFamily: 'var(--font-heading)', letterSpacing: '1.2px' }}>
              MECHANICS KENYA
            </div>
          </div>
        </Link>

        {/* Desktop Links */}
        <nav style={{ display: 'flex', alignItems: 'center', gap: '24px' }} className="desktop-nav">
          {navLinks.map(link => {
            const active = location.pathname === link.path;
            return (
              <Link
                key={link.path}
                to={link.path}
                style={{
                  fontFamily: 'var(--font-heading)',
                  fontSize: '15px',
                  letterSpacing: '0.5px',
                  color: active ? 'var(--red)' : 'var(--black)',
                  fontWeight: active ? 700 : 500,
                  transition: 'color 0.2s'
                }}
              >
                {link.label.toUpperCase()}
              </Link>
            );
          })}
        </nav>

        {/* Action buttons */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          <a
            href={waUrl}
            target="_blank"
            rel="noopener noreferrer"
            style={{
              background: '#25D366',
              color: 'var(--white)',
              padding: '10px 18px',
              borderRadius: '24px',
              boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)',
              display: 'flex',
              alignItems: 'center',
              gap: '6px',
              fontFamily: 'var(--font-heading)',
              fontSize: '13px',
              fontWeight: 600,
              letterSpacing: '0.5px',
              transition: 'transform 0.2s'
            }}
          >
            <WhatsAppVectorIcon tint="var(--white)" size={16} />
            <span>WHATSAPP</span>
          </a>

          <Link
            to="/admin"
            style={{
              background: isAdminAuthenticated ? 'var(--red)' : 'var(--black)',
              color: 'var(--white)',
              padding: '10px 16px',
              borderRadius: '24px',
              boxShadow: '0 4px 12px rgba(17, 17, 17, 0.15)',
              fontFamily: 'var(--font-heading)',
              fontSize: '12px',
              letterSpacing: '0.5px'
            }}
            title="Admin Studio"
          >
            {isAdminAuthenticated ? 'ADMIN ACTIVE' : 'ADMIN'}
          </Link>

          {/* Mobile menu toggle */}
          <button
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            style={{
              background: 'var(--black)',
              color: 'var(--white)',
              width: '40px',
              height: '40px',
              borderRadius: '50%',
              display: 'none',
              alignItems: 'center',
              justifyContent: 'center',
              cursor: 'pointer'
            }}
            className="mobile-menu-btn"
            aria-label="Menu"
          >
            ☰
          </button>
        </div>
      </div>

      {/* Mobile Drawer */}
      {mobileMenuOpen && (
        <div style={{ background: 'var(--black)', padding: '20px', display: 'flex', flexDirection: 'column', gap: '12px' }}>
          {navLinks.map(link => (
            <Link
              key={link.path}
              to={link.path}
              onClick={() => setMobileMenuOpen(false)}
              style={{
                color: location.pathname === link.path ? 'var(--red)' : 'var(--white)',
                fontFamily: 'var(--font-heading)',
                fontSize: '16px',
                padding: '10px 0',
                borderBottom: '1px solid var(--white-12)'
              }}
            >
              {link.label.toUpperCase()}
            </Link>
          ))}
          <Link
            to="/admin"
            onClick={() => setMobileMenuOpen(false)}
            style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '16px', padding: '10px 0' }}
          >
            ADMIN STUDIO →
          </Link>
        </div>
      )}

      <style>{`
        @media (max-width: 900px) {
          .desktop-nav { display: none !important; }
          .mobile-menu-btn { display: flex !important; }
        }
      `}</style>
    </header>
  );
}
