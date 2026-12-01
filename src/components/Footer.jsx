import React from 'react';
import { Link } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { WhatsAppVectorIcon } from './Navbar';
import { buildWhatsAppUrl } from '../utils/helpers';

export function Footer() {
  const { siteData } = useSite();
  const site = siteData.site;
  const waUrl = buildWhatsAppUrl(site.whatsapp, site.greeting);

  return (
    <footer style={{ background: 'var(--black)', color: 'var(--white)', marginTop: '80px' }}>
      <div style={{ height: '6px', background: 'var(--red)', width: '100%' }} />
      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '60px 20px', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '40px' }}>
        <div>
          <h3 style={{ fontSize: '24px', color: 'var(--white)', marginBottom: '16px' }}>{site.name}</h3>
          <p style={{ color: 'var(--white-75)', fontSize: '14px', lineHeight: 1.7, marginBottom: '20px' }}>
            {site.tagline}
          </p>
          <div style={{ display: 'flex', gap: '12px' }}>
            {site.social.facebook && (
              <a href={site.social.facebook} target="_blank" rel="noopener noreferrer" style={{ color: 'var(--red)', fontSize: '14px', fontWeight: 600 }}>
                Facebook: {site.social.facebookHandle}
              </a>
            )}
            {site.social.instagram && (
              <a href={site.social.instagram} target="_blank" rel="noopener noreferrer" style={{ color: 'var(--white-90)', fontSize: '14px', fontWeight: 600 }}>
                Instagram: {site.social.instagramHandle}
              </a>
            )}
          </div>
        </div>

        <div>
          <h4 style={{ fontSize: '18px', color: 'var(--red)', marginBottom: '16px' }}>Quick Links</h4>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            <Link to="/" style={{ color: 'var(--white-90)', fontSize: '14px' }}>Home</Link>
            <Link to="/about" style={{ color: 'var(--white-90)', fontSize: '14px' }}>About Us</Link>
            <Link to="/services" style={{ color: 'var(--white-90)', fontSize: '14px' }}>Services & FAQ</Link>
            <Link to="/parts" style={{ color: 'var(--white-90)', fontSize: '14px' }}>Spare Parts Catalog</Link>
            <Link to="/reviews" style={{ color: 'var(--white-90)', fontSize: '14px' }}>Reviews & Gallery</Link>
            <Link to="/contact" style={{ color: 'var(--white-90)', fontSize: '14px' }}>Contact & Booking</Link>
          </div>
        </div>

        <div>
          <h4 style={{ fontSize: '18px', color: 'var(--red)', marginBottom: '16px' }}>Workshop Desk</h4>
          <p style={{ color: 'var(--white)', fontSize: '15px', fontWeight: 600, marginBottom: '8px' }}>
            {site.phone} / {site.localPhone}
          </p>
          <p style={{ color: 'var(--white-75)', fontSize: '14px', marginBottom: '8px' }}>
            {site.location}
          </p>
          <p style={{ color: 'var(--white-75)', fontSize: '13px', marginBottom: '8px' }}>
            Plus Code: {site.plusCode}
          </p>
          <p style={{ color: 'var(--red)', fontSize: '13px', fontWeight: 600, marginBottom: '16px' }}>
            Price Tier: {site.priceTier}
          </p>
          <a
            href={waUrl}
            target="_blank"
            rel="noopener noreferrer"
             style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '8px',
              background: '#25D366',
              color: 'var(--white)',
              padding: '12px 24px',
              borderRadius: '24px',
              boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)',
              fontFamily: 'var(--font-heading)',
              fontWeight: 600,
              fontSize: '14px'
            }}
          >
            <WhatsAppVectorIcon tint="var(--white)" size={18} />
            <span>OPEN WHATSAPP CHAT</span>
          </a>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '20px', borderTop: '1px solid var(--white-12)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '13px', color: 'var(--white-75)' }}>
        <span>© 2026 {site.name}. All rights reserved.</span>
        <Link to="/admin" style={{ color: 'var(--red)', fontWeight: 600 }}>Admin Studio</Link>
      </div>
    </footer>
  );
}

export function WhatsAppBubble() {
  const { siteData } = useSite();
  const waUrl = buildWhatsAppUrl(siteData.site.whatsapp, siteData.site.greeting);

  return (
    <a
      href={waUrl}
      target="_blank"
      rel="noopener noreferrer"
      style={{
        position: 'fixed',
        bottom: '24px',
        right: '24px',
        zIndex: 999,
        background: '#25D366',
        color: 'var(--white)',
        width: '60px',
        height: '60px',
        borderRadius: '50%',
        boxShadow: '0 4px 14px rgba(37, 211, 102, 0.3)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        transition: 'transform 0.2s'
      }}
      title="Chat on WhatsApp"
    >
      <WhatsAppVectorIcon tint="var(--white)" size={30} />
    </a>
  );
}
