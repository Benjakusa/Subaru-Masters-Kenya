export function formatKes(price) {
  if (price == null || price <= 0) return "Ask for price";
  const formatted = Number(price).toLocaleString('en-US');
  return `KES ${formatted}`;
}

export function normalizeKenyanPhone(raw) {
  if (!raw) return null;
  const cleaned = raw.replace(/[\s\-()]/g, '');
  if (/^\+254[17]\d{8}$/.test(cleaned)) return cleaned.substring(1);
  if (/^254[17]\d{8}$/.test(cleaned)) return cleaned;
  if (/^0[17]\d{8}$/.test(cleaned)) return '254' + cleaned.substring(1);
  return null;
}

export function slugify(str) {
  if (!str) return 'item';
  return str.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-+|-+$/g, '') || 'item';
}

export function buildWhatsAppUrl(phoneDigits, message) {
  const clean = phoneDigits ? phoneDigits.replace(/\D/g, '') : '254743216316';
  return `https://wa.me/${clean}?text=${encodeURIComponent(message)}`;
}

export function buildProductWhatsAppMessage(product, categoryName) {
  const priceText = formatKes(product.price);
  return `Hello Subaru Master Mechanics Kenya,\n\nI would like to order / inquire about this spare part:\n- *${product.name}*\n- Category: ${categoryName}\n- Price: ${priceText}\n- Part No: ${product.partNumber || 'N/A'}\n\nPlease confirm availability and delivery to my location in Kenya/East Africa.`;
}

export function buildBookingWhatsAppMessage(name, phoneNormalized, model, year, plate, service, date, slot, notes) {
  return `Hello Subaru Master Mechanics Kenya,\n\nI would like to book a service slot at Academy Road, Lang'ata:\n\n*Customer Details*\n- Name: ${name}\n- Phone: +${phoneNormalized}\n- Car: ${model} (${year})${plate ? ` [Plate: ${plate}]` : ''}\n\n*Service & Schedule*\n- Service: ${service}\n- Date: ${date}\n- Slot: ${slot}\n${notes ? `\n*Symptoms / Notes*\n${notes}\n\n` : '\n'}Please confirm my appointment slot. Thank you!`;
}

export const BOOKING_EMAIL = 'info@subarumasterskenya.co.ke';

export function buildBookingEmailContent(name, phoneNormalized, model, year, plate, service, date, slot, notes) {
  const subject = `Service Appointment Booking: ${model} (${year}) - ${name}`;
  const body = `Hello Subaru Master Mechanics Kenya,\n\nI would like to book a service appointment at Academy Road, Lang'ata:\n\nCustomer Details:\n- Name: ${name}\n- Phone: +${phoneNormalized}\n- Car: ${model} (${year})${plate ? `\n- Number Plate: ${plate}` : ''}\n\nService & Schedule:\n- Service Required: ${service}\n- Preferred Date: ${date}\n- Time Slot: ${slot}\n${notes && notes !== 'None' ? `\nSymptoms / Notes:\n${notes}\n` : ''}\nPlease confirm my appointment slot. Thank you!`;
  return { subject, body };
}

export function buildMailtoUrl(email, subject, body) {
  return `mailto:${email}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
}

export function sha256(str) {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    const char = str.charCodeAt(i);
    hash = (hash << 5) - hash + char;
    hash |= 0;
  }
  return hash.toString(16);
}
