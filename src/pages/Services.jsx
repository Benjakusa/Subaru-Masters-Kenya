import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSite } from '../context/SiteContext';

export function Services() {
  const { siteData } = useSite();
  const navigate = useNavigate();
  const services = siteData.services.filter(s => s.published);
  const faqList = siteData.faq;
  const [openFaq, setOpenFaq] = useState(null);

  return (
    <div>
      {/* Banner */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '60px 20px', textAlign: 'center' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px' }}>WORKSHOP CAPABILITIES</span>
          <h1 style={{ fontSize: '42px', marginTop: '10px', marginBottom: '16px' }}>Categorized Service Pillars</h1>
          <p style={{ color: 'var(--white-75)', fontSize: '16px' }}>Professional general repair, mechanical engine overhauls, auto-electrical and bodyworks.</p>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '80px 20px' }}>
        {/* Services Grid */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '60px' }}>
          {services.map((srv, idx) => (
            <div key={srv.id} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '40px', alignItems: 'center', background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', overflow: 'hidden' }}>
              <div style={{ height: '320px', background: 'var(--black-05)' }}>
                <img src={srv.image} alt={srv.title} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
              </div>
              <div style={{ padding: '30px' }}>
                <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '13px', letterSpacing: '1px' }}>PILLAR 0{idx + 1}</span>
                <h2 style={{ fontSize: '28px', margin: '8px 0 14px' }}>{srv.title}</h2>
                <p style={{ color: 'var(--black-70)', fontSize: '15px', marginBottom: '20px', lineHeight: 1.6 }}>{srv.summary}</p>
                <h4 style={{ fontSize: '15px', marginBottom: '10px', color: 'var(--black)' }}>What's included:</h4>
                <ul style={{ listStyle: 'none', display: 'flex', flexDirection: 'column', gap: '8px', marginBottom: '24px' }}>
                  {srv.included.map((inc, i) => (
                    <li key={i} style={{ fontSize: '14px', color: 'var(--black-70)', display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <span style={{ color: 'var(--red)', fontWeight: 700 }}>✓</span> {inc}
                    </li>
                  ))}
                </ul>
                <button
                  onClick={() => navigate(`/contact?service=${encodeURIComponent(srv.title)}`)}
                  style={{
                    background: 'var(--red)',
                    color: 'var(--white)',
                    padding: '12px 24px',
                    borderRadius: '4px',
                    fontFamily: 'var(--font-heading)',
                    fontSize: '14px',
                    fontWeight: 600,
                    boxShadow: 'var(--sh-red)',
                    cursor: 'pointer'
                  }}
                >
                  BOOK THIS SERVICE SLOT →
                </button>
              </div>
            </div>
          ))}
        </div>

        {/* FAQ Section */}
        <div style={{ marginTop: '100px' }}>
          <h2 style={{ fontSize: '36px', textAlign: 'center', marginBottom: '40px' }}>Frequently Asked Questions</h2>
          <div style={{ maxWidth: '800px', margin: '0 auto', display: 'flex', flexDirection: 'column', gap: '16px' }}>
            {faqList.map((faq, idx) => {
              const isOpen = openFaq === idx;
              return (
                <div key={idx} style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-sm)', overflow: 'hidden' }}>
                  <button
                    onClick={() => setOpenFaq(isOpen ? null : idx)}
                    style={{
                      width: '100%',
                      padding: '20px 24px',
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      textAlign: 'left',
                      fontFamily: 'var(--font-heading)',
                      fontSize: '18px',
                      fontWeight: 600,
                      color: 'var(--black)',
                      cursor: 'pointer',
                      background: 'var(--white)'
                    }}
                  >
                    <span>{faq.question}</span>
                    <span style={{ color: 'var(--red)', fontSize: '20px' }}>{isOpen ? '−' : '+'}</span>
                  </button>
                  {isOpen && (
                    <div style={{ padding: '0 24px 20px 24px', color: 'var(--black-70)', fontSize: '15px', lineHeight: 1.7 }}>
                      {faq.answer}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
