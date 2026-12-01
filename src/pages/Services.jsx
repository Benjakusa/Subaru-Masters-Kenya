import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { Icon } from '../components/Icon';

export function Services() {
  const { siteData } = useSite();
  const navigate = useNavigate();
  const services = siteData.services.filter(s => s.published);
  const faqList = (siteData.faq || []).filter(
    item => !/admin\s*(passcode|password|panel)|@Kisumu2010/i.test(`${item.question || ''} ${item.answer || ''}`)
  );
  const [openFaq, setOpenFaq] = useState(null);

  return (
    <div>
      {/* Banner */}
      <section className="page-banner">
        <div className="page-banner-inner">
          <span className="eyebrow">Workshop Capabilities</span>
          <h1 className="hero-headline" style={{ marginBottom: '14px', color: 'var(--white)' }}>Categorized Service Pillars</h1>
          <p className="hero-subtext" style={{ color: 'var(--white-75)', fontSize: 'var(--font-md)', marginBottom: 0 }}>
            Professional general repair, mechanical engine overhauls, auto-electrical and bodyworks.
          </p>
        </div>
      </section>

      <div className="container section">
        {/* Services Grid */}
        <div className="stagger-children" style={{ display: 'flex', flexDirection: 'column', gap: 'clamp(28px, 5vw, 52px)' }}>
          {services.map((srv, idx) => (
            <article key={srv.id} className="card grid-auto-lg" style={{ gap: 0, alignItems: 'center' }}>
              <div className="card-media" style={{ height: 'clamp(220px, 34vw, 340px)', width: '100%' }}>
                <img
                  src={srv.image}
                  alt={srv.title}
                  style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
                />
              </div>
              <div style={{ padding: 'clamp(20px, 4vw, 32px)' }}>
                <span className="eyebrow">Pillar 0{idx + 1}</span>
                <h2 style={{ marginBottom: '8px' }}>{srv.title}</h2>
                <div className="section-accent-line" style={{ marginBottom: '12px' }} />
                <p style={{ color: 'var(--black-70)', marginBottom: '18px' }}>{srv.summary}</p>
                <h4 style={{ fontSize: 'var(--font-md)', marginBottom: '10px', color: 'var(--black)' }}>What's included:</h4>
                <ul style={{ listStyle: 'none', padding: 0, margin: '0 0 22px 0', display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  {srv.included.map((inc, i) => (
                    <li
                      key={i}
                      style={{
                        fontSize: 'var(--font-sm)',
                        color: 'var(--black-70)',
                        display: 'flex',
                        alignItems: 'center',
                        gap: '8px'
                      }}
                    >
                      <Icon name="check" size={16} style={{ color: 'var(--red)' }} />
                      <span>{inc}</span>
                    </li>
                  ))}
                </ul>
                <button
                  type="button"
                  onClick={() => navigate(`/contact?service=${encodeURIComponent(srv.title)}`)}
                  className="btn btn-primary"
                >
                  <span>Book This Service Slot</span>
                  <Icon name="arrowRight" size={16} />
                </button>
              </div>
            </article>
          ))}
        </div>

        {/* FAQ Section (Accordion) */}
        <div style={{ marginTop: 'clamp(48px, 7vw, 88px)' }}>
          <div className="scroll-reveal" style={{ textAlign: 'center', marginBottom: 'clamp(22px, 4vw, 36px)' }}>
            <h2 style={{ marginBottom: 0 }}>Frequently Asked Questions</h2>
            <div className="section-accent-line is-centered" />
          </div>
          <div className="stagger-children" style={{ maxWidth: '800px', marginInline: 'auto', display: 'flex', flexDirection: 'column', gap: '14px' }}>
            {faqList.map((faq, idx) => {
              const isOpen = openFaq === idx;
              return (
                <div key={idx} className="acc">
                  <button
                    type="button"
                    onClick={() => setOpenFaq(isOpen ? null : idx)}
                    aria-expanded={isOpen}
                    className="acc-trigger"
                  >
                    <span>{faq.question}</span>
                    <Icon name="plus" size={18} className="acc-icon" />
                  </button>
                  <div className={`acc-panel ${isOpen ? 'is-open' : ''}`} aria-hidden={!isOpen}>
                    {faq.answer}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
