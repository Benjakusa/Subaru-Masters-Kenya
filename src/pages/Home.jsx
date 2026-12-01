import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { formatKes, buildProductWhatsAppMessage, buildWhatsAppUrl } from '../utils/helpers';
import { WhatsAppVectorIcon } from '../components/Navbar';
import { Icon } from '../components/Icon';
import { BlogCard } from '../components/BlogCard';

export function Home() {
  const { siteData, publishedBlogs } = useSite();
  const site = siteData.site;
  const [currentSlide, setCurrentSlide] = useState(0);

  const slides = siteData.slides.filter(s => s.published);
  const featuredProducts = siteData.products.filter(p => p.published && p.featured).slice(0, 4);
  const latestBlogs = publishedBlogs.slice(0, 3);

  useEffect(() => {
    if (slides.length <= 1) return;
    const timer = setInterval(() => {
      setCurrentSlide(prev => (prev + 1) % slides.length);
    }, 5000);
    return () => clearInterval(timer);
  }, [slides.length, currentSlide]);

  const handleNextSlide = () => {
    if (slides.length === 0) return;
    setCurrentSlide(prev => (prev + 1) % slides.length);
  };

  const handlePrevSlide = () => {
    if (slides.length === 0) return;
    setCurrentSlide(prev => (prev - 1 + slides.length) % slides.length);
  };

  const activeSlide = slides[currentSlide] || slides[0];

  return (
    <div>
      {/* Hero Carousel Section */}
      {activeSlide && (
        <section className="hero-section">
          <img
            src={activeSlide.image}
            alt={activeSlide.headline}
            className="hero-img"
          />
          <div className="hero-overlay" />

          <div className="hero-content" key={activeSlide.id}>
            <div className="hero-text-box">
              <h1 className="hero-headline" style={{ marginBottom: '16px', color: 'var(--white)' }}>
                {activeSlide.headline}
              </h1>
              <p className="hero-subtext" style={{ fontSize: 'var(--font-md)', color: 'var(--white-90)', marginBottom: '26px', lineHeight: 1.6 }}>
                {activeSlide.text}
              </p>
              <div className="hero-cta" style={{ display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
                <Link to={`/${activeSlide.btn1Link}`} className="btn btn-primary">
                  {activeSlide.btn1Label}
                </Link>
                {activeSlide.btn2Link && (
                  <Link to={`/${activeSlide.btn2Link}`} className="btn btn-light">
                    {activeSlide.btn2Label}
                  </Link>
                )}
              </div>
            </div>
          </div>

          {/* Carousel controls */}
          {slides.length > 1 && (
            <div className="hero-controls">
              <button
                type="button"
                onClick={handlePrevSlide}
                className="btn btn-secondary btn-icon"
                aria-label="Previous slide"
              >
                <Icon name="chevronLeft" size={20} />
              </button>
              <button
                type="button"
                onClick={handleNextSlide}
                className="btn btn-secondary btn-icon"
                aria-label="Next slide"
              >
                <Icon name="chevronRight" size={20} />
              </button>
            </div>
          )}
        </section>
      )}

      {/* Highlights Strip */}
      <section className="section-compact" style={{ background: 'var(--black)', color: 'var(--white)' }}>
        <div className="container grid-auto-sm stagger-children">
          {[
            { title: 'Genuine & Ex-Japan', desc: 'Original parts and tested imports' },
            { title: 'Experienced Crew', desc: 'Mechanical, electrical & body works' },
            { title: 'East Africa Delivery', desc: 'Kenya & regional parcel dispatch' },
            { title: 'Mid-Range $$ Tier', desc: 'Competitive specialist pricing' }
          ].map((item, idx) => (
            <div
              key={idx}
              style={{
                background: 'rgba(255, 255, 255, 0.06)',
                padding: '18px',
                borderRadius: 'var(--radius-sm)'
              }}
            >
              <h4 style={{ color: 'var(--red)', fontSize: 'var(--font-md)', marginBottom: '6px' }}>{item.title}</h4>
              <p style={{ color: 'var(--white-75)', fontSize: 'var(--font-xs)', marginBottom: 0 }}>{item.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Featured Spare Parts */}
      <section className="container section">
        <div
          className="scroll-reveal"
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'flex-end',
            gap: '12px',
            flexWrap: 'wrap',
            marginBottom: 'clamp(22px, 4vw, 36px)'
          }}
        >
          <div>
            <span className="eyebrow">Catalog Highlights</span>
            <h2 style={{ marginBottom: 0 }}>Genuine Spare Parts &amp; Ex-Japan Units</h2>
            <div className="section-accent-line" />
          </div>
          <Link
            to="/parts"
            className="nav-link"
            style={{
              color: 'var(--red)',
              fontWeight: 700,
              fontSize: 'var(--font-sm)',
              gap: '6px'
            }}
          >
            <span>View All Parts</span>
            <Icon name="arrowRight" size={16} />
          </Link>
        </div>

        <div className="grid-auto-md stagger-children">
          {featuredProducts.map(product => {
            const cat = siteData.categories.find(c => c.id === product.categoryId)?.name || 'Parts';
            const waMsg = buildProductWhatsAppMessage(product, cat);
            const waOrderUrl = buildWhatsAppUrl(site.whatsapp, waMsg);

            return (
              <article key={product.id} className="card" style={{ display: 'flex', flexDirection: 'column' }}>
                <div className="card-media" style={{ height: '200px' }}>
                  <img
                    src={product.images[0] || 'https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=600&q=80'}
                    alt={product.name}
                    style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
                  />
                  <span
                    className={`badge ${product.stock ? '' : 'badge-attention'}`}
                    style={{
                      position: 'absolute',
                      top: '10px',
                      right: '10px',
                      background: 'var(--red)',
                      color: 'var(--white)',
                      fontSize: '0.7rem'
                    }}
                  >
                    {product.stock ? 'IN STOCK' : 'FEW LEFT'}
                  </span>
                </div>
                <div style={{ padding: '18px', display: 'flex', flexDirection: 'column', flex: 1, justifyContent: 'space-between', gap: '14px' }}>
                  <div>
                    <span style={{ fontSize: 'var(--font-xs)', color: 'var(--red)', fontWeight: 700, textTransform: 'uppercase' }}>{cat}</span>
                    <h3 style={{ fontSize: 'var(--font-lg)', margin: '6px 0 8px', color: 'var(--black)' }}>{product.name}</h3>
                    <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>{product.summary}</p>
                  </div>
                  <div>
                    <div style={{ fontSize: 'var(--font-lg)', color: 'var(--black)', fontWeight: 700, marginBottom: '12px' }}>
                      {formatKes(product.price)}
                    </div>
                    <div style={{ display: 'flex', gap: '10px' }}>
                      <Link to={`/parts?product=${product.id}`} className="btn btn-secondary btn-sm" style={{ flex: 1 }}>
                        Details
                      </Link>
                      <a
                        href={waOrderUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="btn btn-whatsapp btn-sm btn-icon"
                        title="Order via WhatsApp"
                        aria-label={`Order ${product.name} via WhatsApp`}
                      >
                        <WhatsAppVectorIcon tint="var(--white)" size={16} />
                      </a>
                    </div>
                  </div>
                </div>
              </article>
            );
          })}
        </div>
      </section>

      {/* Blog Preview — immediately before Lang'ata & Karen Specialists */}
      {latestBlogs.length > 0 && (
        <section className="container section" style={{ paddingTop: 0 }}>
          <div
            className="scroll-reveal"
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'flex-end',
              gap: '12px',
              flexWrap: 'wrap',
              marginBottom: 'clamp(22px, 4vw, 36px)'
            }}
          >
            <div>
              <span className="eyebrow">Insights &amp; Automotive Tips</span>
              <h2 style={{ marginBottom: 0 }}>Latest Articles</h2>
              <div className="section-accent-line" />
            </div>
            <Link
              to="/reviews#blog-section"
              className="nav-link"
              style={{
                color: 'var(--red)',
                fontWeight: 700,
                fontSize: 'var(--font-sm)',
                gap: '6px'
              }}
            >
              <span>View All Articles</span>
              <Icon name="arrowRight" size={16} />
            </Link>
          </div>

          <div className="grid-auto-md stagger-children">
            {latestBlogs.map(article => (
              <BlogCard key={article.id} article={article} />
            ))}
          </div>
        </section>
      )}

      {/* Why Choose Us & Stats */}
      <section className="section" style={{ background: 'var(--black-05)' }}>
        <div className="container grid-auto-lg" style={{ alignItems: 'center' }}>
          <div className="scroll-reveal">
            <span className="eyebrow">Lang'ata &amp; Karen Specialists</span>
            <h2 style={{ marginBottom: '8px' }}>Performance &amp; Reliability Based on Genuine Parts</h2>
            <div className="section-accent-line" style={{ marginBottom: '16px' }} />
            <p style={{ color: 'var(--black-70)', marginBottom: '20px' }}>
              Every Subaru Boxer engine and Symmetrical AWD drivetrain requires precision tooling and specialized knowledge. From Impreza GC8 to Forester SG/SH and Outback BP5, our veteran mechanics handle everything from routine filter replacements to complete engine overhauls.
            </p>
            <div className="grid-stats stagger-children" style={{ marginTop: '24px' }}>
              {site.stats.map((stat, i) => (
                <div
                  key={i}
                  className="card"
                  style={{
                    background: 'var(--white)',
                    padding: 'clamp(14px, 3vw, 20px)',
                    borderRadius: 'var(--radius-sm)'
                  }}
                >
                  <div className="stat-value">{stat.value}</div>
                  <div style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', textTransform: 'uppercase', fontWeight: 600 }}>
                    {stat.label}
                  </div>
                </div>
              ))}
            </div>
          </div>
          <div className="card scroll-reveal" style={{ position: 'relative', height: 'clamp(240px, 42vw, 420px)' }}>
            <div className="card-media" style={{ width: '100%', height: '100%' }}>
              <img
                src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRSlplmbpBmjfjJvQ6mixWiC-zoHdlmdYjFFHfoZSZDfA&s=10"
                alt="Workshop bay"
                style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
              />
            </div>
          </div>
        </div>
      </section>

      {/* CTA Banner */}
      <section className="section scroll-reveal" style={{ background: 'var(--red)', color: 'var(--white)', textAlign: 'center' }}>
        <div className="container" style={{ maxWidth: '800px' }}>
          <h2 style={{ marginBottom: '16px', color: 'var(--white)' }}>Is Your Subaru Due for Service?</h2>
          <p style={{ fontSize: 'var(--font-md)', color: 'var(--white-90)', marginBottom: '26px' }}>
            Chat directly with our workshop desk on WhatsApp or call {site.phone} for honest advice and fast bay bookings.
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '12px', flexWrap: 'wrap' }}>
            <a
              href={buildWhatsAppUrl(site.whatsapp, site.greeting)}
              target="_blank"
              rel="noopener noreferrer"
              className="btn btn-whatsapp"
            >
              <WhatsAppVectorIcon tint="var(--white)" size={18} />
              <span>WhatsApp Us Now</span>
            </a>
            <Link to="/contact" className="btn btn-secondary">
              Book Service Slot
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
}
