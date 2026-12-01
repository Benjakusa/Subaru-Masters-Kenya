import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { formatKes, buildProductWhatsAppMessage, buildWhatsAppUrl } from '../utils/helpers';
import { WhatsAppVectorIcon } from '../components/Navbar';

export function Home() {
  const { siteData } = useSite();
  const site = siteData.site;
  const navigate = useNavigate();
  const [currentSlide, setCurrentSlide] = useState(0);

  const slides = siteData.slides.filter(s => s.published);
  const featuredProducts = siteData.products.filter(p => p.published && p.featured).slice(0, 4);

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
        <div style={{ position: 'relative', height: '540px', background: 'var(--black)', overflow: 'hidden' }}>
          <img
            src={activeSlide.image}
            alt={activeSlide.headline}
            style={{ width: '100%', height: '100%', objectFit: 'cover', opacity: 0.45 }}
          />
          <div style={{ position: 'absolute', inset: 0, background: 'linear-gradient(to right, rgba(17,17,17,0.9), rgba(17,17,17,0.3))' }} />

          <div style={{ position: 'absolute', inset: 0, display: 'flex', alignItems: 'center', maxWidth: '1280px', margin: '0 auto', padding: '0 20px' }}>
            <div style={{ maxWidth: '680px', color: 'var(--white)' }}>
              <div style={{ display: 'inline-block', background: 'var(--red)', padding: '6px 14px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '13px', fontWeight: 600, marginBottom: '16px', boxShadow: 'var(--sh-red)' }}>
                ACADEMY RD, LANG'ATA (MQ73+368) • NAIROBI
              </div>
              <h1 style={{ fontSize: '48px', lineHeight: 1.1, marginBottom: '20px', fontFamily: 'var(--font-heading)' }}>
                {activeSlide.headline}
              </h1>
              <p style={{ fontSize: '17px', color: 'var(--white-90)', marginBottom: '30px', lineHeight: 1.6 }}>
                {activeSlide.text}
              </p>
              <div style={{ display: 'flex', gap: '16px', flexWrap: 'wrap' }}>
                <Link
                  to={`/${activeSlide.btn1Link}`}
                  style={{
                    background: 'var(--red)',
                    color: 'var(--white)',
                    padding: '14px 28px',
                    borderRadius: '4px',
                    fontFamily: 'var(--font-heading)',
                    fontSize: '15px',
                    fontWeight: 600,
                    boxShadow: 'var(--sh-red)'
                  }}
                >
                  {activeSlide.btn1Label.toUpperCase()}
                </Link>
                {activeSlide.btn2Link && (
                  <Link
                    to={`/${activeSlide.btn2Link}`}
                    style={{
                      background: 'var(--white)',
                      color: 'var(--black)',
                      padding: '14px 28px',
                      borderRadius: '4px',
                      fontFamily: 'var(--font-heading)',
                      fontSize: '15px',
                      fontWeight: 600,
                      boxShadow: 'var(--sh-md)'
                    }}
                  >
                    {activeSlide.btn2Label.toUpperCase()}
                  </Link>
                )}
              </div>
            </div>
          </div>

          {/* Carousel controls */}
          {slides.length > 1 && (
            <div style={{ position: 'absolute', bottom: '20px', right: '30px', display: 'flex', gap: '10px' }}>
              <button onClick={handlePrevSlide} style={{ background: 'var(--black)', color: 'var(--white)', width: '40px', height: '40px', borderRadius: '4px', cursor: 'pointer', boxShadow: 'var(--sh-sm)' }}>‹</button>
              <button onClick={handleNextSlide} style={{ background: 'var(--black)', color: 'var(--white)', width: '40px', height: '40px', borderRadius: '4px', cursor: 'pointer', boxShadow: 'var(--sh-sm)' }}>›</button>
            </div>
          )}
        </div>
      )}

      {/* Highlights Strip */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '30px 20px' }}>
        <div style={{ maxWidth: '1280px', margin: '0 auto', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))', gap: '20px' }}>
          {[
            { title: "Genuine & Ex-Japan", desc: "Original parts and tested imports" },
            { title: "Experienced Crew", desc: "Mechanical, electrical & body works" },
            { title: "East Africa Delivery", desc: "Kenya & regional parcel dispatch" },
            { title: "Mid-Range $$ Tier", desc: "Competitive specialist pricing" }
          ].map((item, idx) => (
            <div key={idx} style={{ background: 'rgba(255,255,255,0.06)', padding: '20px', borderRadius: '6px', boxShadow: 'var(--sh-sm)' }}>
              <h4 style={{ color: 'var(--red)', fontSize: '16px', marginBottom: '6px' }}>{item.title}</h4>
              <p style={{ color: 'var(--white-75)', fontSize: '13px' }}>{item.desc}</p>
            </div>
          ))}
        </div>
      </div>

      {/* Featured Spare Parts */}
      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '80px 20px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '40px' }}>
          <div>
            <div style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px', marginBottom: '6px' }}>CATALOG HIGHLIGHTS</div>
            <h2 style={{ fontSize: '36px' }}>Genuine Spare Parts & Ex-Japan Units</h2>
          </div>
          <Link to="/parts" style={{ fontFamily: 'var(--font-heading)', color: 'var(--red)', fontWeight: 600, fontSize: '15px' }}>
            VIEW ALL PARTS →
          </Link>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '24px' }}>
          {featuredProducts.map(product => {
            const cat = siteData.categories.find(c => c.id === product.categoryId)?.name || "Parts";
            const waMsg = buildProductWhatsAppMessage(product, cat);
            const waOrderUrl = buildWhatsAppUrl(site.whatsapp, waMsg);

            return (
              <div key={product.id} style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', overflow: 'hidden', display: 'flex', flexDirection: 'column', transition: 'transform 0.2s' }}>
                <div style={{ height: '200px', background: 'var(--black-05)', position: 'relative' }}>
                  <img src={product.images[0] || "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=600&q=80"} alt={product.name} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                  <span style={{ position: 'absolute', top: '10px', right: '10px', background: 'var(--red)', color: 'var(--white)', padding: '4px 10px', borderRadius: '4px', fontSize: '11px', fontFamily: 'var(--font-heading)' }}>
                    {product.stock ? 'IN STOCK' : 'ORDER'}
                  </span>
                </div>
                <div style={{ padding: '20px', display: 'flex', flexDirection: 'column', flex: 1, justifyContent: 'space-between' }}>
                  <div>
                    <span style={{ fontSize: '12px', color: 'var(--red)', fontWeight: 600, textTransform: 'uppercase' }}>{cat}</span>
                    <h3 style={{ fontSize: '18px', margin: '6px 0 10px', color: 'var(--black)' }}>{product.name}</h3>
                    <p style={{ fontSize: '13px', color: 'var(--black-70)', marginBottom: '16px' }}>{product.summary}</p>
                  </div>
                  <div>
                    <div style={{ fontSize: '20px', fontFamily: 'var(--font-heading)', color: 'var(--black)', fontWeight: 700, marginBottom: '14px' }}>
                      {formatKes(product.price)}
                    </div>
                    <div style={{ display: 'flex', gap: '10px' }}>
                      <Link to={`/parts?product=${product.id}`} style={{ flex: 1, background: 'var(--black)', color: 'var(--white)', textAlign: 'center', padding: '10px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '13px' }}>
                        DETAILS
                      </Link>
                       <a href={waOrderUrl} target="_blank" rel="noopener noreferrer" style={{ background: '#25D366', color: 'var(--white)', padding: '10px 14px', borderRadius: '4px', display: 'flex', alignItems: 'center', justifyContent: 'center', boxShadow: '0 4px 14px rgba(37, 211, 102, 0.4)' }} title="Order via WhatsApp">
                        <WhatsAppVectorIcon tint="var(--white)" size={16} />
                      </a>
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Why Choose Us & Stats */}
      <div style={{ background: 'var(--black-05)', padding: '80px 20px' }}>
        <div style={{ maxWidth: '1280px', margin: '0 auto', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '50px', alignItems: 'center' }}>
          <div>
            <div style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px', marginBottom: '6px' }}>LANG'ATA & KAREN SPECIALISTS</div>
            <h2 style={{ fontSize: '38px', marginBottom: '20px' }}>Performance & Reliability Based on Genuine Parts</h2>
            <p style={{ color: 'var(--black-70)', fontSize: '15px', lineHeight: 1.7, marginBottom: '20px' }}>
              Every Subaru Boxer engine and Symmetrical AWD drivetrain requires precision tooling and specialized knowledge. From Impreza GC8 to Forester SG/SH and Outback BP5, our veteran mechanics handle everything from routine filter replacements to complete engine overhauls.
            </p>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '20px', marginTop: '30px' }}>
              {site.stats.map((stat, i) => (
                <div key={i} style={{ background: 'var(--white)', padding: '20px', borderRadius: '6px', boxShadow: 'var(--sh-sm)' }}>
                  <div style={{ fontSize: '32px', fontFamily: 'var(--font-heading)', color: 'var(--red)', fontWeight: 700 }}>{stat.value}</div>
                  <div style={{ fontSize: '13px', color: 'var(--black-70)', textTransform: 'uppercase' }}>{stat.label}</div>
                </div>
              ))}
            </div>
          </div>
          <div style={{ position: 'relative', height: '420px', borderRadius: '8px', overflow: 'hidden', boxShadow: 'var(--sh-lg)' }}>
            <img src="https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=1000&q=80" alt="Workshop bay" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
          </div>
        </div>
      </div>

      {/* CTA Banner */}
      <div style={{ background: 'var(--red)', color: 'var(--white)', padding: '80px 20px', textAlign: 'center', boxShadow: 'var(--sh-red)' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <h2 style={{ fontSize: '40px', marginBottom: '20px', fontFamily: 'var(--font-heading)' }}>IS YOUR SUBARU DUE FOR SERVICE?</h2>
          <p style={{ fontSize: '18px', color: 'var(--white-90)', marginBottom: '30px' }}>
            Chat directly with our workshop desk on WhatsApp or call {site.phone} for honest advice and fast bay bookings.
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '16px', flexWrap: 'wrap' }}>
            <a href={buildWhatsAppUrl(site.whatsapp, site.greeting)} target="_blank" rel="noopener noreferrer" style={{ background: '#25D366', color: 'var(--white)', padding: '14px 28px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '15px', fontWeight: 600, boxShadow: '0 4px 14px rgba(37, 211, 102, 0.4)', display: 'inline-flex', alignItems: 'center', gap: '8px' }}>
              <WhatsAppVectorIcon tint="var(--white)" size={18} />
              <span>WHATSAPP US NOW</span>
            </a>
            <Link to="/contact" style={{ background: 'var(--black)', color: 'var(--white)', padding: '14px 28px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '15px', fontWeight: 600, boxShadow: 'var(--sh-md)' }}>
              BOOK SERVICE SLOT
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
