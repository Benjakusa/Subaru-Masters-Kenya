import React from 'react';
import { Link } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { WhatsAppVectorIcon } from './Navbar';
import { Icon } from './Icon';
import { buildWhatsAppUrl } from '../utils/helpers';
import smkLogoWhite from '../assets/smk-logo-white.png';

export function Footer() {
  const { siteData } = useSite();
  const site = siteData.site;
  const waUrl = buildWhatsAppUrl(site.whatsapp, site.greeting);

  const socialLinks = [
    { key: 'facebook', url: site.social.facebook, label: 'Visit Facebook Page', icon: 'facebook' },
    { key: 'instagram', url: site.social.instagram, label: 'Visit Instagram Page', icon: 'instagram' },
    { key: 'youtube', url: site.social.youtube, label: 'Visit YouTube Channel', icon: 'youtube' }
  ].filter(item => Boolean(item.url));

  return (
    <footer style={{ background: 'var(--black)', color: 'var(--white)', marginTop: 'clamp(40px, 6vw, 80px)' }}>
      <div style={{ height: '6px', background: 'var(--red)', width: '100%' }} />
      <div className="container section grid-auto-md" style={{ gap: 'clamp(24px, 4vw, 40px)' }}>
        <div>
          <Link to="/" className="footer-logo-box" aria-label={site.name}>
            <img src={smkLogoWhite} alt={site.name} className="footer-logo-img" />
          </Link>
          <p style={{ color: 'var(--white-75)', marginBottom: '18px' }}>
            {site.tagline}
          </p>
          {socialLinks.length > 0 && (
            <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
              {socialLinks.map(item => (
                <a
                  key={item.key}
                  href={item.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="btn btn-icon footer-social-btn"
                  aria-label={item.label}
                  title={item.label}
                >
                  <Icon name={item.icon} size={18} />
                </a>
              ))}
            </div>
          )}
        </div>

        <div>
          <h4 style={{ color: 'var(--red)', marginBottom: '14px' }}>Quick Links</h4>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            <Link to="/" style={{ color: 'var(--white-90)', fontSize: 'var(--font-sm)' }}>Home</Link>
            <Link to="/about" style={{ color: 'var(--white-90)', fontSize: 'var(--font-sm)' }}>About Us</Link>
            <Link to="/services" style={{ color: 'var(--white-90)', fontSize: 'var(--font-sm)' }}>Services &amp; FAQ</Link>
            <Link to="/parts" style={{ color: 'var(--white-90)', fontSize: 'var(--font-sm)' }}>Spare Parts Catalog</Link>
            <Link to="/reviews" style={{ color: 'var(--white-90)', fontSize: 'var(--font-sm)' }}>Reviews &amp; Blogs</Link>
            <Link to="/contact" style={{ color: 'var(--white-90)', fontSize: 'var(--font-sm)' }}>Contact &amp; Booking</Link>
          </div>
        </div>

        <div>
          <h4 style={{ color: 'var(--red)', marginBottom: '14px' }}>Workshop Desk</h4>
          <p style={{ color: 'var(--white)', fontWeight: 600, marginBottom: '8px' }}>
            {site.phone} / {site.localPhone}
          </p>
          <p style={{ color: 'var(--white-75)', marginBottom: '8px' }}>
            {site.location}
          </p>
          <p style={{ color: 'var(--white-75)', fontSize: 'var(--font-xs)', marginBottom: '16px' }}>
            Plus Code: {site.plusCode}
          </p>
          <a
            href={waUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="btn btn-whatsapp"
          >
            <WhatsAppVectorIcon tint="var(--white)" size={18} />
            <span>Open WhatsApp Chat</span>
          </a>
        </div>
      </div>

      <div
        className="container"
        style={{
          paddingBlock: '18px',
          borderTop: '1px solid var(--white-12)',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '12px',
          flexWrap: 'wrap',
          fontSize: 'var(--font-xs)',
          color: 'var(--white-75)'
        }}
      >
        <span>© 2026 {site.name}. All rights reserved.</span>
        <span>Powered by Lakenode Technologies</span>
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
      className="whatsapp-fab"
      title="Chat on WhatsApp"
      aria-label="Chat on WhatsApp"
    >
      <WhatsAppVectorIcon tint="var(--white)" size={26} />
    </a>
  );
}
