import React from 'react';
import { useSite } from '../context/SiteContext';
import { Icon } from '../components/Icon';

export function About() {
  const { siteData } = useSite();
  const about = siteData.about;
  const site = siteData.site;

  return (
    <div>
      {/* Banner */}
      <section className="page-banner">
        <div className="page-banner-inner">
          <span className="eyebrow">About Us</span>
          <h1 className="hero-headline" style={{ marginBottom: '14px', color: 'var(--white)' }}>{about.heading}</h1>
          <p className="hero-subtext" style={{ color: 'var(--white-75)', fontSize: 'var(--font-md)', marginBottom: 0 }}>
            Academy Road, Lang'ata (Plus Code: {site.plusCode})
          </p>
        </div>
      </section>

      <div className="container section">
        <div className="grid-auto-lg" style={{ alignItems: 'start' }}>
          <div className="scroll-reveal">
            <h2 style={{ marginBottom: '8px' }}>Our Story &amp; Workshop Philosophy</h2>
            <div className="section-accent-line" style={{ marginBottom: '16px' }} />
            <div style={{ color: 'var(--black-70)', fontSize: 'var(--font-sm)', lineHeight: 1.75, whiteSpace: 'pre-line' }}>
              {about.story}
            </div>
          </div>

          <div className="stagger-children" style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
            <div className="card" style={{ background: 'var(--black-05)', padding: 'clamp(18px, 3vw, 24px)' }}>
              <h3 style={{ color: 'var(--red)', marginBottom: '10px' }}>Our Mission</h3>
              <p style={{ color: 'var(--black)', marginBottom: 0 }}>{about.mission}</p>
            </div>
            <div className="card" style={{ background: 'var(--black-05)', padding: 'clamp(18px, 3vw, 24px)' }}>
              <h3 style={{ color: 'var(--red)', marginBottom: '10px' }}>Our Vision</h3>
              <p style={{ color: 'var(--black)', marginBottom: 0 }}>{about.vision}</p>
            </div>
          </div>
        </div>

        {/* Core Values */}
        <div style={{ marginTop: 'clamp(40px, 6vw, 72px)' }}>
          <div className="scroll-reveal" style={{ textAlign: 'center', marginBottom: 'clamp(22px, 4vw, 36px)' }}>
            <h2 style={{ marginBottom: 0 }}>Core Pillars &amp; Standards</h2>
            <div className="section-accent-line is-centered" />
          </div>
          <div className="grid-auto-md stagger-children">
            {about.values.map((val, idx) => (
              <div key={idx} className="card" style={{ padding: 'clamp(18px, 3.5vw, 30px)' }}>
                <div style={{ fontSize: 'var(--font-h3)', fontWeight: 700, color: 'var(--red)', marginBottom: '8px' }}>
                  0{idx + 1}
                </div>
                <h3 style={{ marginBottom: '10px' }}>{val.title}</h3>
                <p style={{ color: 'var(--black-70)', marginBottom: 0 }}>{val.text}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Supported Models */}
        <div
          className="scroll-reveal"
          style={{
            marginTop: 'clamp(40px, 6vw, 72px)',
            background: 'var(--black)',
            color: 'var(--white)',
            padding: 'clamp(24px, 5vw, 52px) clamp(16px, 4vw, 36px)',
            borderRadius: 'var(--radius-md)',
            boxShadow: 'var(--sh-lg)'
          }}
        >
          <h2 style={{ color: 'var(--white)', marginBottom: '8px' }}>Subaru Models Serviced</h2>
          <div className="section-accent-line" style={{ marginBottom: '14px' }} />
          <p style={{ color: 'var(--white-75)', marginBottom: '24px' }}>
            Specialized diagnostic equipment and genuine spare parts availability across all popular Kenyan Subaru chassis:
          </p>
          <div className="grid-auto-sm stagger-children">
            {about.models.map((model, i) => (
              <div
                key={i}
                className="badge"
                style={{
                  background: 'rgba(255, 255, 255, 0.08)',
                  color: 'var(--white)',
                  padding: '12px 16px',
                  fontSize: 'var(--font-sm)',
                  fontWeight: 600,
                  justifyContent: 'flex-start',
                  gap: '8px'
                }}
              >
                <Icon name="check" size={16} style={{ color: 'var(--red)' }} />
                <span>{model}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
