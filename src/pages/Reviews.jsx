import React, { useState } from 'react';
import { useSite } from '../context/SiteContext';
import { GALLERY_CATEGORIES } from '../data/seedData';

export function Reviews() {
  const { siteData } = useSite();
  const reviews = siteData.reviews.filter(r => r.published);
  const gallery = siteData.gallery.filter(g => g.published);

  const [activeCategory, setActiveCategory] = useState('All');
  const [lightboxImg, setLightboxImg] = useState(null);

  const filteredGallery = activeCategory === 'All'
    ? gallery
    : gallery.filter(g => g.category.toLowerCase() === activeCategory.toLowerCase());

  return (
    <div>
      {/* Banner */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '60px 20px', textAlign: 'center' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px' }}>TRUST & GALLERY</span>
          <h1 style={{ fontSize: '42px', marginTop: '10px', marginBottom: '16px' }}>Customer Reviews & Workshop Gallery</h1>
          <p style={{ color: 'var(--white-75)', fontSize: '16px' }}>Verified Subaru owner experiences and real workshop restoration bays in Lang'ata.</p>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '80px 20px' }}>
        {/* Reviews Section */}
        <h2 style={{ fontSize: '36px', marginBottom: '40px', textAlign: 'center' }}>What Subaru Owners Say</h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '24px', marginBottom: '100px' }}>
          {reviews.map(rev => (
            <div key={rev.id} style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', gap: '4px', color: '#FFC107', marginBottom: '16px', fontSize: '18px' }}>
                  {Array.from({ length: rev.rating }).map((_, i) => <span key={i}>★</span>)}
                </div>
                <p style={{ color: 'var(--black-70)', fontSize: '15px', lineHeight: 1.7, marginBottom: '24px', fontStyle: 'italic' }}>
                  "{rev.text}"
                </p>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '14px', borderTop: '1px solid var(--black-05)', paddingTop: '16px' }}>
                <div style={{ width: '48px', height: '48px', borderRadius: '50%', background: 'var(--black-05)', overflow: 'hidden' }}>
                  {rev.photo && <img src={rev.photo} alt={rev.name} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />}
                </div>
                <div>
                  <h4 style={{ fontSize: '16px', color: 'var(--black)' }}>{rev.name}</h4>
                  <p style={{ fontSize: '12px', color: 'var(--red)', fontWeight: 600 }}>{rev.car} • {rev.service}</p>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Gallery Section */}
        <div style={{ textAlign: 'center', marginBottom: '40px' }}>
          <h2 style={{ fontSize: '36px', marginBottom: '20px' }}>Workshop Photo Gallery</h2>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '10px', flexWrap: 'wrap' }}>
            {GALLERY_CATEGORIES.map(cat => (
              <button
                key={cat}
                onClick={() => setActiveCategory(cat)}
                style={{
                  background: activeCategory === cat ? 'var(--red)' : 'var(--black-05)',
                  color: activeCategory === cat ? 'var(--white)' : 'var(--black)',
                  padding: '8px 18px',
                  borderRadius: '4px',
                  fontFamily: 'var(--font-heading)',
                  fontSize: '13px',
                  fontWeight: 600,
                  cursor: 'pointer',
                  boxShadow: activeCategory === cat ? 'var(--sh-red)' : 'none'
                }}
              >
                {cat.toUpperCase()}
              </button>
            ))}
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '20px' }}>
          {filteredGallery.map(item => (
            <div
              key={item.id}
              onClick={() => setLightboxImg(item)}
              style={{
                height: '240px',
                borderRadius: '8px',
                overflow: 'hidden',
                boxShadow: 'var(--sh-md)',
                cursor: 'pointer',
                position: 'relative',
                background: 'var(--black)'
              }}
            >
              <img src={item.image} alt={item.caption} style={{ width: '100%', height: '100%', objectFit: 'cover', opacity: 0.9, transition: 'transform 0.3s' }} />
              <div style={{ position: 'absolute', inset: 0, background: 'linear-gradient(to top, rgba(17,17,17,0.8), transparent)', display: 'flex', alignItems: 'flex-end', padding: '16px' }}>
                <span style={{ color: 'var(--white)', fontSize: '14px', fontFamily: 'var(--font-heading)' }}>{item.caption}</span>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Lightbox Modal */}
      {lightboxImg && (
        <div style={{ position: 'fixed', inset: 0, zIndex: 2000, background: 'rgba(17,17,17,0.85)', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '20px' }} onClick={() => setLightboxImg(null)}>
          <div style={{ maxWidth: '800px', width: '100%', background: 'var(--black)', borderRadius: '8px', overflow: 'hidden', boxShadow: 'var(--sh-lg)' }} onClick={e => e.stopPropagation()}>
            <img src={lightboxImg.image} alt={lightboxImg.caption} style={{ width: '100%', maxHeight: '70vh', objectFit: 'contain' }} />
            <div style={{ padding: '20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <p style={{ color: 'var(--white)', fontSize: '15px' }}>{lightboxImg.caption}</p>
              <button onClick={() => setLightboxImg(null)} style={{ background: 'var(--red)', color: 'var(--white)', padding: '8px 16px', borderRadius: '4px', cursor: 'pointer', fontFamily: 'var(--font-heading)' }}>CLOSE</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
