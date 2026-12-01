import React, { useState } from 'react';
import { useSite } from '../context/SiteContext';
import { normalizeKenyanPhone, buildBookingWhatsAppMessage, buildWhatsAppUrl } from '../utils/helpers';
import { WhatsAppVectorIcon } from '../components/Navbar';
import { SUBARU_MODELS } from '../data/seedData';
import { FloatingInput } from '../components/FloatingInput';

export function Contact() {
  const { siteData, showToast } = useSite();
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
  const [lastBookingMsg, setLastBookingMsg] = useState(null);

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
    if (!fullName.trim()) errs.fullName = "Full name is required";
    const norm = normalizeKenyanPhone(phone);
    if (!norm) errs.phone = "Valid Kenyan phone number required (e.g. 0743216316)";
    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!validate()) {
      showToast("Please fix the highlighted form errors");
      return;
    }

    const normPhone = normalizeKenyanPhone(phone);
    const finalModel = model === 'Other' ? (customModel || 'Custom Subaru') : model;
    const msg = buildBookingWhatsAppMessage(
      fullName,
      normPhone,
      finalModel,
      year,
      plate || 'Not provided',
      service,
      date,
      slot,
      notes || 'None'
    );

    setLastBookingMsg(msg);
    showToast("Booking message generated successfully!");
    const waUrl = buildWhatsAppUrl(site.whatsapp, msg);
    window.open(waUrl, '_blank');
  };

  return (
    <div style={{ background: 'var(--black-05)', minHeight: '100vh', paddingBottom: '80px' }}>
      {/* Header Banner */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '60px 20px', textAlign: 'center' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <div style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px', marginBottom: '8px' }}>FAST BAY BOOKINGS & WORKSHOP DESK</div>
          <h1 style={{ fontSize: '42px', marginBottom: '16px' }}>Contact & Service Booking</h1>
          <p style={{ fontSize: '16px', color: 'var(--white-75)' }}>
            Book your service bay or spare parts consultation in under 60 seconds. Direct integration with our Academy Road, Lang'ata workshop desk.
          </p>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '80px 20px', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '50px', alignItems: 'start' }}>
        {/* Booking Form */}
        <div style={{ background: 'var(--white)', padding: '40px', borderRadius: '8px', boxShadow: 'var(--sh-lg)' }}>
          <h2 style={{ fontSize: '28px', marginBottom: '24px' }}>Service Appointment Form</h2>
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            <FloatingInput
              label="Full Name"
              required
              placeholder="e.g. James Mwangi"
              value={fullName}
              onChange={e => { setFullName(e.target.value); setErrors(prev => ({ ...prev, fullName: null })); }}
            />
            {errors.fullName && <span style={{ color: 'var(--red)', fontSize: '12px', marginTop: '-10px', marginBottom: '10px', display: 'block' }}>{errors.fullName}</span>}

            <FloatingInput
              label="Phone Number (Kenyan)"
              required
              placeholder="e.g. 0743216316"
              value={phone}
              onChange={e => { setPhone(e.target.value); setErrors(prev => ({ ...prev, phone: null })); }}
            />
            {errors.phone && <span style={{ color: 'var(--red)', fontSize: '12px', marginTop: '-10px', marginBottom: '10px', display: 'block' }}>{errors.phone}</span>}

            <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '14px' }}>
              <FloatingInput
                label="Subaru Model"
                required
                asSelect
                value={model}
                onChange={e => setModel(e.target.value)}
              >
                {SUBARU_MODELS.map((m, i) => <option key={i} value={m}>{m}</option>)}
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
              {services.map((s, i) => <option key={i} value={s}>{s}</option>)}
            </FloatingInput>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '14px' }}>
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

            <button
              type="submit"
              style={{
                background: 'var(--red)',
                color: 'var(--white)',
                padding: '14px 24px',
                borderRadius: '24px',
                fontFamily: 'var(--font-heading)',
                fontSize: '15px',
                fontWeight: 600,
                boxShadow: '0 4px 12px rgba(208, 2, 27, 0.25)',
                cursor: 'pointer',
                width: '100%',
                marginTop: '10px'
              }}
            >
              CONFIRM & OPEN WHATSAPP CHAT
            </button>
          </form>

          {lastBookingMsg && (
            <div style={{ marginTop: '30px', background: 'var(--black)', color: 'var(--white)', padding: '20px', borderRadius: '8px' }}>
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
                  background: '#25D366',
                  color: 'var(--white)',
                  padding: '12px 20px',
                  borderRadius: '24px',
                  fontFamily: 'var(--font-heading)',
                  fontSize: '13px',
                  fontWeight: 600,
                  boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)'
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
                background: '#25D366',
                color: 'var(--white)',
                padding: '12px 20px',
                borderRadius: '24px',
                fontFamily: 'var(--font-heading)',
                fontSize: '13px',
                fontWeight: 600,
                boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)'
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
                <div key={i} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '14px', borderBottom: '1px solid var(--black-05)', paddingBottom: '8px' }}>
                  <span style={{ fontWeight: 500 }}>{h.day}</span>
                  <span style={{ color: h.closed ? 'var(--red)' : 'var(--black-70)', fontWeight: h.closed ? 600 : 400 }}>
                    {h.closed ? 'Closed' : `${h.open} – ${h.close}`}
                  </span>
                </div>
              ))}
            </div>
          </div>

          <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '30px', borderRadius: '8px', boxShadow: 'var(--sh-lg)' }}>
            <h3 style={{ fontSize: '20px', color: 'var(--red)', marginBottom: '12px' }}>Emergency Recovery</h3>
            <p style={{ fontSize: '14px', color: 'var(--white-75)', lineHeight: 1.6, marginBottom: '16px' }}>
              Stuck on Lang'ata Road, Karen, or Southern Bypass with a broken axle or overheating engine? Contact our emergency response team immediately via WhatsApp or direct call.
            </p>
            <a
              href={buildWhatsAppUrl(site.whatsapp, "Emergency Subaru Recovery Assistance needed.")}
              target="_blank"
              rel="noopener noreferrer"
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '8px',
                background: '#25D366',
                color: 'var(--white)',
                padding: '12px 20px',
                borderRadius: '24px',
                fontFamily: 'var(--font-heading)',
                fontSize: '13px',
                fontWeight: 600,
                boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)'
              }}
            >
              <WhatsAppVectorIcon tint="var(--white)" size={16} />
              <span>EMERGENCY WHATSAPP</span>
            </a>
          </div>
        </div>
      </div>
    </div>
  );
}
