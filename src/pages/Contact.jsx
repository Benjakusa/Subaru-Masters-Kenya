import React, { useState } from 'react';
import { useSite } from '../context/SiteContext';
import {
  BOOKING_EMAIL,
  normalizeKenyanPhone,
  buildBookingEmailContent,
  buildMailtoUrl,
  buildWhatsAppUrl
} from '../utils/helpers';
import { WhatsAppVectorIcon } from '../components/Navbar';
import { SUBARU_MODELS } from '../data/seedData';
import { FloatingInput } from '../components/FloatingInput';
import { Icon } from '../components/Icon';

export function Contact() {
  const { siteData, showToast, addBooking } = useSite();
  const site = siteData.site;

  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [model, setModel] = useState(SUBARU_MODELS[0]);
  const [customModel, setCustomModel] = useState('');
  const [year, setYear] = useState('2022');
  const [plate, setPlate] = useState('');
  const [service, setService] = useState('Routine Maintenance & Diagnostics');
  const [date, setDate] = useState(new Date().toISOString().split('T')[0]);
  const [slot, setSlot] = useState('Morning (8:00 AM – 12:00 PM)');
  const [notes, setNotes] = useState('');

  const [errors, setErrors] = useState({});
  const [lastBookingEmail, setLastBookingEmail] = useState(null);

  const services = [
    'Routine Maintenance & Diagnostics',
    'Engine & Transmission Specialists',
    'Suspension, Brakes & Steering',
    'Electrical & Bodywork',
    'Spare Parts Inquiry',
    'Ex-Japan Engine Swap Consultation'
  ];

  const validate = () => {
    const errs = {};
    if (!fullName.trim()) errs.fullName = 'Full name is required';
    const norm = normalizeKenyanPhone(phone);
    if (!norm) errs.phone = 'Valid Kenyan phone number required (e.g. 0743216316)';
    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!validate()) {
      showToast('Please fix the highlighted form errors');
      return;
    }

    const normPhone = normalizeKenyanPhone(phone);
    const finalModel = model === 'Other' ? (customModel || 'Custom Subaru') : model;
    const { subject, body } = buildBookingEmailContent(
      fullName,
      normPhone,
      finalModel,
      year,
      plate || '',
      service,
      date,
      slot,
      notes || ''
    );

    const mailtoUrl = buildMailtoUrl(BOOKING_EMAIL, subject, body);
    addBooking({
      fullName,
      phone: `+${normPhone}`,
      carModel: finalModel,
      carYear: year,
      plate: plate || 'Not provided',
      service,
      preferredDate: date,
      timeSlot: slot,
      notes: notes || 'None'
    });
    setLastBookingEmail({ subject, body, mailtoUrl });
    showToast(`Opening email to ${BOOKING_EMAIL}`);
    window.location.href = mailtoUrl;
  };

  return (
    <div style={{ background: 'var(--black-05)', minHeight: '100vh', paddingBottom: 'clamp(40px, 6vw, 80px)' }}>
      {/* Header Banner */}
      <section className="page-banner">
        <div className="page-banner-inner">
          <span className="eyebrow">Fast Bay Bookings &amp; Workshop Desk</span>
          <h1 className="hero-headline" style={{ marginBottom: '14px', color: 'var(--white)' }}>Contact &amp; Service Booking</h1>
          <p className="hero-subtext" style={{ fontSize: 'var(--font-md)', color: 'var(--white-75)', marginBottom: 0 }}>
            Book your service bay or spare parts consultation in under 60 seconds. Direct integration with our Academy Road, Lang'ata workshop desk.
          </p>
        </div>
      </section>

      <div className="container section grid-auto-lg" style={{ alignItems: 'start' }}>
        {/* Booking Form */}
        <div className="card-padded scroll-reveal" style={{ boxShadow: 'var(--sh-lg)' }}>
          <h2 style={{ marginBottom: '6px' }}>Service Appointment Form</h2>
          <div className="section-accent-line" style={{ marginBottom: '20px' }} />
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <div>
              <FloatingInput
                label="Full Name"
                required
                hasError={Boolean(errors.fullName)}
                placeholder="e.g. James Mwangi"
                value={fullName}
                onChange={e => {
                  setFullName(e.target.value);
                  setErrors(prev => ({ ...prev, fullName: null }));
                }}
              />
              {errors.fullName && (
                <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', marginTop: '6px', display: 'block', fontWeight: 600 }}>
                  {errors.fullName}
                </span>
              )}
            </div>

            <div>
              <FloatingInput
                label="Phone Number (Kenyan)"
                required
                hasError={Boolean(errors.phone)}
                type="tel"
                placeholder="e.g. 0743216316"
                value={phone}
                onChange={e => {
                  setPhone(e.target.value);
                  setErrors(prev => ({ ...prev, phone: null }));
                }}
              />
              {errors.phone && (
                <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', marginTop: '6px', display: 'block', fontWeight: 600 }}>
                  {errors.phone}
                </span>
              )}
            </div>

            <div className="grid-2-1">
              <FloatingInput
                label="Subaru Model"
                required
                asSelect
                value={model}
                onChange={e => setModel(e.target.value)}
              >
                {SUBARU_MODELS.map((m, i) => (
                  <option key={i} value={m}>{m}</option>
                ))}
                <option value="Other">Other / Custom</option>
              </FloatingInput>

              <FloatingInput
                label="Year"
                required
                asSelect
                value={year}
                onChange={e => setYear(e.target.value)}
              >
                {Array.from({ length: 28 }).map((_, i) => {
                  const yr = 2026 - i;
                  return <option key={yr} value={yr}>{yr}</option>;
                })}
              </FloatingInput>
            </div>

            {model === 'Other' && (
              <FloatingInput
                label="Specify Model"
                required
                placeholder="e.g. Exiga / Leone"
                value={customModel}
                onChange={e => setCustomModel(e.target.value)}
              />
            )}

            <FloatingInput
              label="Number Plate (Optional)"
              placeholder="e.g. KBR 123A"
              value={plate}
              onChange={e => setPlate(e.target.value)}
            />

            <FloatingInput
              label="Service Required"
              required
              asSelect
              value={service}
              onChange={e => setService(e.target.value)}
            >
              {services.map((s, i) => (
                <option key={i} value={s}>{s}</option>
              ))}
            </FloatingInput>

            <div className="grid-2">
              <FloatingInput
                label="Preferred Date"
                required
                type="date"
                value={date}
                onChange={e => setDate(e.target.value)}
              />

              <FloatingInput
                label="Time Slot"
                required
                asSelect
                value={slot}
                onChange={e => setSlot(e.target.value)}
              >
                <option value="Morning (8:00 AM – 12:00 PM)">Morning (8:00 AM – 12:00 PM)</option>
                <option value="Afternoon (1:00 PM – 5:00 PM)">Afternoon (1:00 PM – 5:00 PM)</option>
              </FloatingInput>
            </div>

            <FloatingInput
              label="Symptoms / Notes (Optional)"
              asTextarea
              rows={3}
              placeholder="Mention any warning lights, noises, or parts required..."
              value={notes}
              onChange={e => setNotes(e.target.value)}
            />

            <button type="submit" className="btn btn-primary btn-block" style={{ marginTop: '4px' }}>
              <Icon name="mail" size={18} />
              <span>Confirm &amp; Send via Email</span>
            </button>
          </form>

          {lastBookingEmail && (
            <div style={{ marginTop: '24px', background: 'var(--black)', color: 'var(--white)', padding: '20px', borderRadius: 'var(--radius-sm)' }}>
              <h4 style={{ color: 'var(--red)', marginBottom: '10px' }}>Booking Email Ready ({BOOKING_EMAIL})</h4>
              <p style={{ fontSize: 'var(--font-xs)', whiteSpace: 'pre-line', marginBottom: '14px', color: 'var(--white-90)' }}>
                {lastBookingEmail.body}
              </p>
              <a
                href={lastBookingEmail.mailtoUrl}
                className="btn btn-primary btn-sm"
              >
                <Icon name="mail" size={16} />
                <span>Send to {BOOKING_EMAIL}</span>
              </a>
            </div>
          )}
        </div>

        {/* Workshop Info & Hours */}
        <div className="stagger-children" style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
          <div className="card-padded">
            <h3 style={{ marginBottom: '14px' }}>Workshop Contact Info</h3>
            <p style={{ fontWeight: 700, marginBottom: '6px' }}>{site.phone} / {site.localPhone}</p>
            <p style={{ color: 'var(--black-70)', marginBottom: '6px' }}>{site.email}</p>
            <p style={{ color: 'var(--black-70)', marginBottom: '6px' }}>{site.location}</p>
            <p style={{ color: 'var(--black-70)', fontSize: 'var(--font-xs)', marginBottom: '16px' }}>Plus Code: {site.plusCode}</p>
            <a
              href={buildWhatsAppUrl(site.whatsapp, site.greeting)}
              target="_blank"
              rel="noopener noreferrer"
              className="btn btn-whatsapp"
            >
              <WhatsAppVectorIcon tint="var(--white)" size={16} />
              <span>Direct WhatsApp Desk</span>
            </a>
          </div>

          <div className="card-padded">
            <h3 style={{ marginBottom: '14px' }}>Opening Hours</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
              {site.hours.map((h, i) => (
                <div
                  key={i}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    flexWrap: 'wrap',
                    gap: '6px',
                    fontSize: 'var(--font-sm)',
                    borderBottom: '1px solid var(--black-05)',
                    paddingBottom: '8px'
                  }}
                >
                  <span style={{ fontWeight: 600 }}>{h.day}</span>
                  <span style={{ color: h.closed ? 'var(--red)' : 'var(--black-70)', fontWeight: h.closed ? 700 : 400 }}>
                    {h.closed ? 'Closed' : `${h.open} – ${h.close}`}
                  </span>
                </div>
              ))}
            </div>
          </div>

          <div className="card-padded" style={{ background: 'var(--black)', color: 'var(--white)', boxShadow: 'var(--sh-lg)' }}>
            <h3 style={{ color: 'var(--red)', marginBottom: '12px' }}>Emergency Recovery</h3>
            <p style={{ color: 'var(--white-75)', marginBottom: '16px' }}>
              Stuck on Lang'ata Road, Karen, or Southern Bypass with a broken axle or overheating engine? Contact our emergency response team immediately via WhatsApp or direct call.
            </p>
            <a
              href={buildWhatsAppUrl(site.whatsapp, 'Emergency Subaru Recovery Assistance needed.')}
              target="_blank"
              rel="noopener noreferrer"
              className="btn btn-whatsapp"
            >
              <WhatsAppVectorIcon tint="var(--white)" size={16} />
              <span>Emergency WhatsApp</span>
            </a>
          </div>
        </div>
      </div>
    </div>
  );
}
