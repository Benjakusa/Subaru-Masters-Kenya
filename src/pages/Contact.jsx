import React, { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { SUBARU_MODELS } from '../data/seedData';
import { normalizeKenyanPhone, buildBookingWhatsAppMessage, buildWhatsAppUrl } from '../utils/helpers';
import { WhatsAppVectorIcon } from '../components/Navbar';

export function Contact() {
  const { siteData, addBooking, bookings } = useSite();
  const site = siteData.site;
  const [searchParams] = searchParams => useSearchParams();
  const preselectedService = new URLSearchParams(window.location.search).get('service');

  const services = siteData.services.filter(s => s.published).map(s => s.title);

  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [model, setModel] = useState(SUBARU_MODELS[0]);
  const [customModel, setCustomModel] = useState('');
  const [year, setYear] = useState('2016');
  const [plate, setPlate] = useState('');
  const [service, setService] = useState(preselectedService || services[0] || 'General Periodic Servicing');
  const [date, setDate] = useState(() => new Date().toISOString().split('T')[0]);
  const [slot, setSlot] = useState('Morning (8:00 AM – 12:00 PM)');
  const [notes, setNotes] = useState('');

  const [errors, setErrors] = useState({});
  const [lastBookingMsg, setLastBookingMsg] = useState(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    const errs = {};
    if (!fullName.trim()) errs.fullName = 'Full name is required';
    const normPhone = normalizeKenyanPhone(phone);
    if (!normPhone) errs.phone = 'Valid Kenyan phone number required (e.g. 0743216316)';
    const finalModel = model === 'Other' ? customModel.trim() : model;
    if (model === 'Other' && !finalModel) errs.model = 'Please specify Subaru model';
    if (!date) errs.date = 'Preferred date is required';

    if (Object.keys(errs).length > 0) {
      setErrors(errs);
      return;
    }

    const bookingData = {
      fullName: fullName.trim(),
      phone: `+${normPhone}`,
      carModel: finalModel,
      carYear: year,
      plate: plate.trim().toUpperCase(),
      service,
      preferredDate: date,
      timeSlot: slot,
      notes: notes.trim()
    };

    addBooking(bookingData);
    const msg = buildBookingWhatsAppMessage(
      fullName.trim(),
      normPhone,
      finalModel,
      year,
      plate.trim().toUpperCase(),
      service,
      date,
      slot,
      notes.trim()
    );
    setLastBookingMsg(msg);
  };

  return (
    <div>
      {/* Banner */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '60px 20px', textAlign: 'center' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px' }}>BOOK A BAY</span>
          <h1 style={{ fontSize: '42px', marginTop: '10px', marginBottom: '16px' }}>Contact & Service Booking</h1>
          <p style={{ color: 'var(--white-75)', fontSize: '16px' }}>Schedule your Subaru inspection or repair slot in under 60 seconds.</p>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '80px 20px', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '50px', alignItems: 'start' }}>
        {/* Booking Form */}
        <div style={{ background: 'var(--white)', padding: '40px', borderRadius: '8px', boxShadow: 'var(--sh-lg)' }}>
          <h2 style={{ fontSize: '28px', marginBottom: '24px' }}>Service Appointment Form</h2>
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
            <div>
              <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>FULL NAME *</label>
              <input
                type="text"
                placeholder="e.g. James Mwangi"
                value={fullName}
                onChange={e => { setFullName(e.target.value); setErrors(prev => ({ ...prev, fullName: null })); }}
                style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
              />
              {errors.fullName && <span style={{ color: 'var(--red)', fontSize: '12px' }}>{errors.fullName}</span>}
            </div>

            <div>
              <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>PHONE NUMBER (KENYAN) *</label>
              <input
                type="text"
                placeholder="e.g. 0743216316"
                value={phone}
                onChange={e => { setPhone(e.target.value); setErrors(prev => ({ ...prev, phone: null })); }}
                style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
              />
              {errors.phone && <span style={{ color: 'var(--red)', fontSize: '12px' }}>{errors.phone}</span>}
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '14px' }}>
              <div>
                <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>SUBARU MODEL *</label>
                <select
                  value={model}
                  onChange={e => setModel(e.target.value)}
                  style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
                >
                  {SUBARU_MODELS.map((m, i) => <option key={i} value={m}>{m}</option>)}
                  <option value="Other">Other / Custom</option>
                </select>
              </div>
              <div>
                <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>YEAR *</label>
                <select
                  value={year}
                  onChange={e => setYear(e.target.value)}
                  style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
                >
                  {Array.from({ length: 28 }).map((_, i) => {
                    const yr = 2026 - i;
                    return <option key={yr} value={yr}>{yr}</option>;
                  })}
                </select>
              </div>
            </div>

            {model === 'Other' && (
              <div>
                <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>SPECIFY MODEL *</label>
                <input
                  type="text"
                  placeholder="e.g. Exiga / Leone"
                  value={customModel}
                  onChange={e => setCustomModel(e.target.value)}
                  style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
                />
              </div>
            )}

            <div>
              <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>NUMBER PLATE (OPTIONAL)</label>
              <input
                type="text"
                placeholder="e.g. KBR 123A"
                value={plate}
                onChange={e => setPlate(e.target.value)}
                style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
              />
            </div>

            <div>
              <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>SERVICE REQUIRED *</label>
              <select
                value={service}
                onChange={e => setService(e.target.value)}
                style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
              >
                {services.map((s, i) => <option key={i} value={s}>{s}</option>)}
              </select>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '14px' }}>
              <div>
                <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>PREFERRED DATE *</label>
                <input
                  type="date"
                  value={date}
                  onChange={e => setDate(e.target.value)}
                  style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
                />
              </div>
              <div>
                <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>TIME SLOT *</label>
                <select
                  value={slot}
                  onChange={e => setSlot(e.target.value)}
                  style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}
                >
                  <option value="Morning (8:00 AM – 12:00 PM)">Morning (8:00 AM – 12:00 PM)</option>
                  <option value="Afternoon (1:00 PM – 5:00 PM)">Afternoon (1:00 PM – 5:00 PM)</option>
                </select>
              </div>
            </div>

            <div>
              <label style={{ display: 'block', fontFamily: 'var(--font-heading)', fontSize: '13px', marginBottom: '6px' }}>SYMPTOMS / NOTES (OPTIONAL)</label>
              <textarea
                rows={3}
                placeholder="Mention any warning lights, noises, or parts required..."
                value={notes}
                onChange={e => setNotes(e.target.value)}
                style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '14px', resize: 'vertical' }}
              />
            </div>

            <button
              type="submit"
              style={{
                background: 'var(--red)',
                color: 'var(--white)',
                padding: '14px',
                borderRadius: '4px',
                fontFamily: 'var(--font-heading)',
                fontSize: '15px',
                fontWeight: 600,
                boxShadow: 'var(--sh-red)',
                cursor: 'pointer',
                width: '100%'
              }}
            >
              CONFIRM & OPEN WHATSAPP CHAT
            </button>
          </form>

          {lastBookingMsg && (
            <div style={{ marginTop: '30px', background: 'var(--black)', color: 'var(--white)', padding: '20px', borderRadius: '6px' }}>
              <h4 style={{ color: 'var(--red)', marginBottom: '10px' }}>Booking Ready</h4>
              <p style={{ fontSize: '13px', whiteSpace: 'pre-line', marginBottom: '14px', color: 'var(--white-90)' }}>{lastBookingMsg}</p>
              <a
                href={buildWhatsAppUrl(site.whatsapp, lastBookingMsg)}
                target="_blank"
                rel="noopener noreferrer"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '8px',
                  background: 'var(--red)',
                  color: 'var(--white)',
                  padding: '10px 16px',
                  borderRadius: '4px',
                  fontFamily: 'var(--font-heading)',
                  fontSize: '13px',
                  fontWeight: 600
                }}
              >
                <WhatsAppVectorIcon tint="var(--white)" size={16} />
                <span>SEND TO WHATSAPP DESK</span>
              </a>
            </div>
          )}
        </div>

        {/* Workshop Info & Hours */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '30px' }}>
          <div style={{ background: 'var(--white)', padding: '30px', borderRadius: '8px', boxShadow: 'var(--sh-md)' }}>
            <h3 style={{ fontSize: '20px', marginBottom: '16px' }}>Workshop Contact Info</h3>
            <p style={{ fontSize: '15px', fontWeight: 600, marginBottom: '6px' }}>{site.phone} / {site.localPhone}</p>
            <p style={{ color: 'var(--black-70)', fontSize: '14px', marginBottom: '6px' }}>{site.email}</p>
            <p style={{ color: 'var(--black-70)', fontSize: '14px', marginBottom: '6px' }}>{site.location}</p>
            <p style={{ color: 'var(--black-70)', fontSize: '13px', marginBottom: '16px' }}>Plus Code: {site.plusCode}</p>
            <a
              href={buildWhatsAppUrl(site.whatsapp, site.greeting)}
              target="_blank"
              rel="noopener noreferrer"
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '8px',
                background: 'var(--red)',
                color: 'var(--white)',
                padding: '10px 16px',
                borderRadius: '4px',
                fontFamily: 'var(--font-heading)',
                fontSize: '13px',
                fontWeight: 600
              }}
            >
              <WhatsAppVectorIcon tint="var(--white)" size={16} />
              <span>DIRECT WHATSAPP DESK</span>
            </a>
          </div>

          <div style={{ background: 'var(--white)', padding: '30px', borderRadius: '8px', boxShadow: 'var(--sh-md)' }}>
            <h3 style={{ fontSize: '20px', marginBottom: '16px' }}>Opening Hours</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
              {site.hours.map((h, i) => (
                <div key={i} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 12px', background: h.closed ? 'var(--black-05)' : 'var(--black-05)', borderRadius: '4px', fontSize: '14px' }}>
                  <span style={{ fontWeight: 600 }}>{h.day}</span>
                  <span style={{ color: h.closed ? 'var(--red)' : 'var(--black-70)' }}>{h.closed ? 'Closed' : `${h.open} – ${h.close}`}</span>
                </div>
              ))}
            </div>
          </div>

          {bookings.length > 0 && (
            <div style={{ background: 'var(--white)', padding: '30px', borderRadius: '8px', boxShadow: 'var(--sh-md)' }}>
              <h3 style={{ fontSize: '20px', marginBottom: '16px' }}>Your Saved Bookings ({bookings.length})</h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                {bookings.map(b => (
                  <div key={b.id} style={{ background: 'var(--black-05)', padding: '12px', borderRadius: '4px', fontSize: '13px' }}>
                    <div style={{ fontWeight: 600, color: 'var(--red)' }}>{b.service}</div>
                    <div>{b.carModel} ({b.carYear}) • {b.preferredDate}</div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
