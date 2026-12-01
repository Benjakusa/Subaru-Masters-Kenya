import React, { useEffect, useRef, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { GALLERY_CATEGORIES } from '../data/seedData';
import { Icon } from '../components/Icon';
import { BlogCard } from '../components/BlogCard';
import { useModalFocusTrap } from '../utils/springSystem';

export function Reviews() {
  const { siteData, publishedBlogs } = useSite();
  const location = useLocation();
  const reviews = siteData.reviews.filter(r => r.published);
  const gallery = siteData.gallery.filter(g => g.published);

  const [activeCategory, setActiveCategory] = useState('All');
  const [lightboxImg, setLightboxImg] = useState(null);
  const lightboxRef = useRef(null);

  useModalFocusTrap(Boolean(lightboxImg), () => setLightboxImg(null), lightboxRef);

  useEffect(() => {
    if (location.hash === '#blog-section') {
      const el = document.getElementById('blog-section');
      if (el) {
        setTimeout(() => el.scrollIntoView({ behavior: 'smooth', block: 'start' }), 80);
      }
    }
  }, [location.hash]);

  const filteredGallery =
    activeCategory === 'All'
      ? gallery
      : gallery.filter(g => g.category.toLowerCase() === activeCategory.toLowerCase());

  return (
    <div>
      {/* Banner */}
      <section className="page-banner">
        <div className="page-banner-inner">
          <span className="eyebrow">Trust &amp; Gallery</span>
          <h1 className="hero-headline" style={{ marginBottom: '14px', color: 'var(--white)' }}>Customer Reviews &amp; Workshop Gallery</h1>
          <p className="hero-subtext" style={{ color: 'var(--white-75)', fontSize: 'var(--font-md)', marginBottom: 0 }}>
            Verified Subaru owner experiences and real workshop restoration bays in Lang'ata.
          </p>
        </div>
      </section>

      <div className="container section">
        {/* Reviews Section */}
        <div className="scroll-reveal" style={{ textAlign: 'center', marginBottom: 'clamp(22px, 4vw, 36px)' }}>
          <h2 style={{ marginBottom: 0 }}>What Subaru Owners Say</h2>
          <div className="section-accent-line is-centered" />
        </div>
        <div className="grid-auto-md stagger-children" style={{ marginBottom: 'clamp(48px, 7vw, 88px)' }}>
          {reviews.map(rev => (
            <article key={rev.id} className="card" style={{ padding: 'clamp(18px, 3.5vw, 30px)', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', gap: '4px', marginBottom: '14px' }} aria-label={`${rev.rating} out of 5 stars`}>
                  {Array.from({ length: rev.rating }).map((_, i) => (
                    <Icon key={i} name="star" size={16} fill="#FFC107" stroke="#FFC107" />
                  ))}
                </div>
                <p style={{ color: 'var(--black-70)', marginBottom: '20px', fontStyle: 'italic' }}>
                  "{rev.text}"
                </p>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '12px', borderTop: '1px solid var(--black-05)', paddingTop: '14px' }}>
                <div style={{ width: '46px', height: '46px', flexShrink: 0, borderRadius: '50%', background: 'var(--black-05)', overflow: 'hidden' }}>
                  {rev.photo && (
                    <img src={rev.photo} alt={rev.name} style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }} />
                  )}
                </div>
                <div>
                  <h4 style={{ fontSize: 'var(--font-md)', color: 'var(--black)', marginBottom: '2px' }}>{rev.name}</h4>
                  <p style={{ fontSize: 'var(--font-xs)', color: 'var(--red)', fontWeight: 600, marginBottom: 0 }}>
                    {rev.car} • {rev.service}
                  </p>
                </div>
              </div>
            </article>
          ))}
        </div>

        {/* Gallery Section */}
        <div className="scroll-reveal" style={{ textAlign: 'center', marginBottom: 'clamp(22px, 4vw, 34px)' }}>
          <h2 style={{ marginBottom: '6px' }}>Workshop Photo Gallery</h2>
          <div className="section-accent-line is-centered" style={{ marginBottom: '18px' }} />
          <div style={{ display: 'flex', justifyContent: 'center', gap: '8px', flexWrap: 'wrap' }}>
            {GALLERY_CATEGORIES.map(cat => (
              <button
                key={cat}
                type="button"
                onClick={() => setActiveCategory(cat)}
                className={`chip ${activeCategory === cat ? 'is-selected' : ''}`}
              >
                {cat}
              </button>
            ))}
          </div>
        </div>

        <div className="grid-auto-md stagger-children">
          {filteredGallery.map(item => (
            <button
              key={item.id}
              type="button"
              onClick={() => setLightboxImg(item)}
              className="card"
              style={{
                height: '240px',
                padding: 0,
                position: 'relative',
                background: 'var(--black)',
                display: 'block',
                width: '100%',
                textAlign: 'left',
                border: 'none'
              }}
            >
              <div className="card-media" style={{ width: '100%', height: '100%' }}>
                <img
                  src={item.image}
                  alt={item.caption}
                  style={{ width: '100%', height: '100%', objectFit: 'cover', opacity: 0.9, display: 'block' }}
                />
              </div>
              <div
                style={{
                  position: 'absolute',
                  inset: 0,
                  background: 'linear-gradient(to top, rgba(17,17,17,0.75), transparent 60%)',
                  display: 'flex',
                  alignItems: 'flex-end',
                  padding: '16px',
                  pointerEvents: 'none'
                }}
              >
                <span style={{ color: 'var(--white)', fontSize: 'var(--font-sm)', fontWeight: 600 }}>{item.caption}</span>
              </div>
            </button>
          ))}
        </div>

        {/* Blog / Latest Articles Section directly below Workshop Photo Gallery */}
        <section id="blog-section" style={{ marginTop: 'clamp(48px, 7vw, 88px)', scrollMarginTop: '110px' }}>
          <div className="scroll-reveal" style={{ textAlign: 'center', marginBottom: 'clamp(22px, 4vw, 36px)' }}>
            <span className="eyebrow">Insights &amp; Automotive Tips</span>
            <h2 style={{ marginBottom: '8px' }}>Latest Articles</h2>
            <div className="section-accent-line is-centered" style={{ marginBottom: '12px' }} />
            <p style={{ color: 'var(--black-70)', maxWidth: '620px', marginInline: 'auto', marginBottom: 0 }}>
              Practical Subaru maintenance guides, diagnostic advice, and workshop insights from our mechanics in Lang'ata.
            </p>
          </div>

          {publishedBlogs.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 'clamp(28px, 5vw, 48px) 20px', background: 'var(--black-05)', borderRadius: 'var(--radius-md)' }}>
              <h3 style={{ marginBottom: '8px' }}>No articles published yet</h3>
              <p style={{ color: 'var(--black-70)', marginBottom: 0 }}>Check back soon for new maintenance tips and garage updates.</p>
            </div>
          ) : (
            <div className="grid-auto-md stagger-children">
              {publishedBlogs.map(article => (
                <BlogCard key={article.id} article={article} />
              ))}
            </div>
          )}
        </section>
      </div>

      {/* Lightbox Modal */}
      {lightboxImg && (
        <div className="modal-backdrop" onClick={() => setLightboxImg(null)}>
          <div
            ref={lightboxRef}
            className="modal-panel"
            style={{ maxWidth: '800px', background: 'var(--black)' }}
            onClick={e => e.stopPropagation()}
            role="dialog"
            aria-modal="true"
            aria-label={lightboxImg.caption}
          >
            <img
              src={lightboxImg.image}
              alt={lightboxImg.caption}
              style={{ width: '100%', maxHeight: '70vh', objectFit: 'contain', display: 'block' }}
            />
            <div style={{ padding: '16px 20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '12px', flexWrap: 'wrap' }}>
              <p style={{ color: 'var(--white)', marginBottom: 0 }}>{lightboxImg.caption}</p>
              <button type="button" onClick={() => setLightboxImg(null)} className="btn btn-primary btn-sm modal-close-btn">
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
