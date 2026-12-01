import { slugify } from './helpers';

export const MAX_BRIEF_WORDS = 20;
export const MAX_IMAGE_SIZE_BYTES = 2 * 1024 * 1024; // 2 MB
export const ALLOWED_IMAGE_TYPES = ['image/png', 'image/jpeg', 'image/jpg', 'image/webp'];

/**
 * Counts non-empty words in a string.
 */
export function countWords(text) {
  if (!text || typeof text !== 'string') return 0;
  const trimmed = text.trim();
  if (!trimmed) return 0;
  return trimmed.split(/\s+/).length;
}

/**
 * Truncates text to at most maxWords words.
 */
export function enforceWordLimit(text, maxWords = MAX_BRIEF_WORDS) {
  if (!text || typeof text !== 'string') return '';
  const words = text.trim().split(/\s+/).filter(Boolean);
  if (words.length <= maxWords) return text.trim();
  return words.slice(0, maxWords).join(' ');
}

/**
 * Generates a unique SEO-friendly slug for an article, avoiding collisions with existing articles.
 */
export function generateUniqueSlug(title, existingBlogs = [], currentId = null) {
  const base = slugify(title || 'article');
  const taken = new Set(
    existingBlogs
      .filter(b => b.id !== currentId && b.slug)
      .map(b => b.slug.toLowerCase())
  );
  if (!taken.has(base)) return base;
  let counter = 2;
  while (taken.has(`${base}-${counter}`)) {
    counter += 1;
  }
  return `${base}-${counter}`;
}

/**
 * Sanitizes rich-text HTML to prevent XSS while preserving safe formatting tags.
 */
export function sanitizeArticleHtml(html) {
  if (!html || typeof html !== 'string') return '';

  if (typeof DOMParser === 'undefined') {
    return html
      .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, '')
      .replace(/on\w+="[^"]*"/gi, '')
      .replace(/javascript:/gi, '');
  }

  const ALLOWED_TAGS = new Set([
    'H1', 'H2', 'H3', 'H4', 'P', 'BR', 'STRONG', 'B', 'EM', 'I', 'U',
    'UL', 'OL', 'LI', 'A', 'IMG', 'BLOCKQUOTE', 'DIV', 'SPAN'
  ]);

  const doc = new DOMParser().parseFromString(html, 'text/html');

  const cleanNode = node => {
    const children = Array.from(node.childNodes);
    for (const child of children) {
      if (child.nodeType === 1) {
        const tag = child.tagName.toUpperCase();
        if (!ALLOWED_TAGS.has(tag)) {
          if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'IFRAME' || tag === 'OBJECT' || tag === 'EMBED') {
            child.remove();
            continue;
          }
          // Unwrap disallowed container tags cleanly
          const frag = doc.createDocumentFragment();
          cleanNode(child);
          while (child.firstChild) {
            frag.appendChild(child.firstChild);
          }
          child.replaceWith(frag);
          continue;
        }

        // Strip unsafe attributes
        for (const attr of Array.from(child.attributes)) {
          const name = attr.name.toLowerCase();
          const val = attr.value.trim();
          if (name.startsWith('on') || name === 'style') {
            child.removeAttribute(attr.name);
            continue;
          }
          if (tag === 'A' && (name === 'href' || name === 'target' || name === 'rel')) {
            if (name === 'href' && !/^(https?:|mailto:|\/|#)/i.test(val)) {
              child.removeAttribute('href');
            }
            continue;
          }
          if (tag === 'IMG' && (name === 'src' || name === 'alt')) {
            if (name === 'src' && !/^(https?:|data:image\/(png|jpeg|jpg|webp);base64,|\/)/i.test(val)) {
              child.removeAttribute('src');
            }
            continue;
          }
          child.removeAttribute(attr.name);
        }

        if (tag === 'A' && child.getAttribute('href')) {
          child.setAttribute('target', '_blank');
          child.setAttribute('rel', 'noopener noreferrer');
        }

        cleanNode(child);
      }
    }
  };

  cleanNode(doc.body);
  return doc.body.innerHTML;
}

/**
 * Extracts plain text from HTML content (useful to check non-empty rich text).
 */
export function stripHtml(html) {
  if (!html || typeof html !== 'string') return '';
  return html.replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' ').trim();
}

/**
 * Validates an uploaded image File for type and size.
 */
export function validateImageFile(file) {
  if (!file) return { valid: false, error: 'No file selected.' };
  if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
    return { valid: false, error: 'Only PNG, JPG, JPEG, and WebP images are supported.' };
  }
  if (file.size > MAX_IMAGE_SIZE_BYTES) {
    return { valid: false, error: 'Image must be 2 MB or smaller.' };
  }
  return { valid: true, error: null };
}

/**
 * Compresses an uploaded image File onto an offscreen canvas so its Data URL
 * stays safely under Firestore's 250 KB per-field limit.
 */
export function compressImageToDataUrl(file, maxWidth = 1200, maxLength = 190_000) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error('Failed to read image file'));
    reader.onload = ev => {
      const rawDataUrl = ev.target?.result;
      if (!rawDataUrl || typeof rawDataUrl !== 'string') {
        reject(new Error('Invalid image data'));
        return;
      }
      if (rawDataUrl.length <= maxLength) {
        resolve(rawDataUrl);
        return;
      }
      const img = new Image();
      img.onerror = () => resolve(rawDataUrl);
      img.onload = () => {
        const scale = Math.min(1, maxWidth / Math.max(img.width || 1, img.height || 1));
        const w = Math.max(1, Math.round(img.width * scale));
        const h = Math.max(1, Math.round(img.height * scale));
        const canvas = document.createElement('canvas');
        canvas.width = w;
        canvas.height = h;
        const ctx = canvas.getContext('2d');
        if (!ctx) {
          resolve(rawDataUrl);
          return;
        }
        ctx.drawImage(img, 0, 0, w, h);
        for (const q of [0.8, 0.65, 0.5, 0.35]) {
          const out = canvas.toDataURL('image/jpeg', q);
          if (out.length <= maxLength || q === 0.35) {
            resolve(out);
            return;
          }
        }
      };
      img.src = rawDataUrl;
    };
    reader.readAsDataURL(file);
  });
}

/**
 * Formats an ISO date string into a clean human-readable date.
 */
export function formatArticleDate(isoDate) {
  if (!isoDate) return '';
  const parsed = new Date(isoDate);
  if (Number.isNaN(parsed.getTime())) return String(isoDate);
  return parsed.toLocaleDateString('en-KE', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  });
}

/**
 * Builds the canonical full URL for a blog article using the app's HashRouter format.
 */
export function buildArticleUrl(slug) {
  if (typeof window === 'undefined') return `#/blog/${slug}`;
  return `${window.location.origin}${window.location.pathname}#/blog/${slug}`;
}

/**
 * Validates and normalizes an article payload before persistence.
 */
export function validateBlogPayload(payload, existingBlogs = []) {
  const errors = {};
  const title = (payload.title || '').trim();
  const author = (payload.author || '').trim();
  const briefDescription = (payload.briefDescription || '').trim();
  const sanitizedContent = sanitizeArticleHtml(payload.content || '');
  const plainContent = stripHtml(sanitizedContent);
  const featuredImage = (payload.featuredImage || '').trim();
  const status = payload.status === 'published' ? 'published' : 'draft';

  if (!title) errors.title = 'Article title is required.';
  if (!author) errors.author = 'Author name is required.';
  if (!briefDescription) {
    errors.briefDescription = 'Brief description is required.';
  } else if (countWords(briefDescription) > MAX_BRIEF_WORDS) {
    errors.briefDescription = `Brief description cannot exceed ${MAX_BRIEF_WORDS} words.`;
  }
  if (!plainContent) errors.content = 'Full article content is required.';
  if (!featuredImage) errors.featuredImage = 'Featured image is required.';

  if (Object.keys(errors).length > 0) {
    return { valid: false, errors, article: null };
  }

  const now = new Date().toISOString();
  const slug = generateUniqueSlug(title, existingBlogs, payload.id);
  const existing = existingBlogs.find(b => b.id === payload.id);

  const article = {
    id: payload.id || `blog_${Date.now()}`,
    title,
    slug,
    author,
    briefDescription,
    content: sanitizedContent,
    featuredImage,
    status,
    createdAt: existing?.createdAt || payload.createdAt || now,
    updatedAt: now,
    publishedAt:
      status === 'published'
        ? existing?.publishedAt || payload.publishedAt || now
        : null
  };

  return { valid: true, errors: {}, article };
}
