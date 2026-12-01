import React from 'react';
import { useSite } from '../context/SiteContext';

export function About() {
  const { siteData } = useSite();
  const about = siteData.about;
  const site = siteData.site;

  return (
    <div>
      {/* Banner */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '60px 20px', textAlign: 'center' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px' }}>ABOUT US</span>
          <h1 style={{ fontSize: '42px', marginTop: '10px', marginBottom: '16px' }}>{about.heading}</h1>
          <p style={{ color: 'var(--white-75)', fontSize: '16px' }}>Academy Road, Lang'ata (Plus Code: {site.plusCode})</p>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '80px 20px' }}>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '50px', alignItems: 'start' }}>
          <div>
            <h2 style={{ fontSize: '30px', marginBottom: '20px' }}>Our Story & Workshop Philosophy</h2>
            <div style={{ color: 'var(--black-70)', fontSize: '16px', lineHeight: 1.8, whiteSpace: 'pre-line' }}>
              {about.story}
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
            <div style={{ background: 'var(--black-05)', padding: '24px', borderRadius: '8px', boxShadow: 'var(--sh-sm)' }}>
              <h3 style={{ color: 'var(--red)', fontSize: '20px', marginBottom: '10px' }}>Our Mission</h3>
              <p style={{ color: 'var(--black)', fontSize: '15px', lineHeight: 1.6 }}>{about.mission}</p>
            </div>
            <div style={{ background: 'var(--black-05)', padding: '24px', borderRadius: '8px', boxShadow: 'var(--sh-sm)' }}>
              <h3 style={{ color: 'var(--red)', fontSize: '20px', marginBottom: '10px' }}>Our Vision</h3>
              <p style={{ color: 'var(--black)', fontSize: '15px', lineHeight: 1.6 }}>{about.vision}</p>
            </div>
          </div>
        </div>

        {/* Core Values */}
        <div style={{ marginTop: '80px' }}>
          <h2 style={{ fontSize: '32px', textAlign: 'center', marginBottom: '40px' }}>Core Pillars & Standards</h2>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '24px' }}>
            {about.values.map((val, idx) => (
              <div key={idx} style={{ background: 'var(--white)', padding: '30px', borderRadius: '8px', boxShadow: 'var(--sh-md)' }}>
                <div style={{ fontSize: '24px', fontFamily: 'var(--font-heading)', color: 'var(--red)', marginBottom: '10px' }}>0{idx + 1}</div>
                <h3 style={{ fontSize: '20px', marginBottom: '12px' }}>{val.title}</h3>
                <p style={{ color: 'var(--black-70)', fontSize: '15px', lineHeight: 1.6 }}>{val.text}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Supported Models */}
        <div style={{ marginTop: '80px', background: 'var(--black)', color: 'var(--white)', padding: '60px 40px', borderRadius: '8px', boxShadow: 'var(--sh-lg)' }}>
          <h2 style={{ fontSize: '30px', color: 'var(--white)', marginBottom: '20px' }}>Subaru Models Serviced</h2>
          <p style={{ color: 'var(--white-75)', fontSize: '15px', marginBottom: '30px' }}>
            Specialized diagnostic equipment and genuine spare parts availability across all popular Kenyan Subaru chassis:
          </p>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '14px' }}>
            {about.models.map((model, i) => (
              <div key={i} style={{ background: 'rgba(255,255,255,0.08)', padding: '14px 18px', borderRadius: '4px', fontSize: '14px', fontFamily: 'var(--font-heading)', letterSpacing: '0.5px' }}>
                ✓ {model}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
