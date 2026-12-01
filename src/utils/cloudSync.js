import {
  commitFirestoreUpsert,
  deleteFirestoreDoc,
  isFirebaseConfigured,
  refreshCloudSession,
  runFirestoreQuery
} from './firebaseClient';

const ALLOWED_PRODUCT_UPDATE = [
  'name', 'categoryId', 'price', 'comparePrice', 'stock', 'models',
  'partNumber', 'summary', 'description', 'images', 'featured', 'published'
];
const ALLOWED_CATEGORY_UPDATE = ['slug', 'name', 'order', 'published'];
const ALLOWED_SLIDE_UPDATE = [
  'image', 'headline', 'text', 'btn1Label', 'btn1Link',
  'btn2Label', 'btn2Link', 'align', 'overlay', 'published'
];
const ALLOWED_BLOG_UPDATE = [
  'title', 'slug', 'author', 'briefDescription', 'content',
  'featuredImage', 'status', 'publishedAt'
];

function cleanOptionalStrings(obj, keys) {
  const out = { ...obj };
  for (const k of keys) {
    if (out[k] === undefined || out[k] === null || out[k] === '') {
      delete out[k];
    }
  }
  return out;
}

export function productToFirestore(p) {
  return cleanOptionalStrings(
    {
      name: String(p.name || 'Spare Part').slice(0, 160),
      categoryId: String(p.categoryId || 'cat_service_kits').slice(0, 128),
      price: Number.isFinite(Number(p.price)) ? Math.max(0, Math.trunc(Number(p.price))) : 0,
      comparePrice: Number.isFinite(Number(p.comparePrice)) ? Math.max(0, Math.trunc(Number(p.comparePrice))) : undefined,
      stock: Boolean(p.stock),
      models: Array.isArray(p.models) ? p.models.slice(0, 20) : [],
      partNumber: p.partNumber ? String(p.partNumber).slice(0, 80) : undefined,
      summary: p.summary ? String(p.summary).slice(0, 400) : undefined,
      description: p.description ? String(p.description).slice(0, 4000) : undefined,
      images: Array.isArray(p.images) ? p.images.filter(Boolean).slice(0, 4) : [],
      featured: Boolean(p.featured),
      published: Boolean(p.published),
      created: Number.isFinite(Number(p.created)) ? Math.trunc(Number(p.created)) : Date.now()
    },
    ['comparePrice', 'partNumber', 'summary', 'description']
  );
}

export function categoryToFirestore(c) {
  return {
    slug: String(c.slug || c.name || 'category').toLowerCase().replace(/[^a-z0-9-]+/g, '-').slice(0, 128),
    name: String(c.name || 'Category').slice(0, 100),
    order: Number.isFinite(Number(c.order)) ? Math.trunc(Number(c.order)) : 1,
    published: c.published !== false
  };
}

export function slideToFirestore(s) {
  return cleanOptionalStrings(
    {
      image: String(s.image || '').slice(0, 250000),
      headline: String(s.headline || 'Subaru Master Mechanics Kenya').slice(0, 200),
      text: String(s.text || '').slice(0, 400),
      btn1Label: String(s.btn1Label || 'Book Service').slice(0, 80),
      btn1Link: String(s.btn1Link || 'contact').slice(0, 120),
      btn2Label: s.btn2Label ? String(s.btn2Label).slice(0, 80) : undefined,
      btn2Link: s.btn2Link ? String(s.btn2Link).slice(0, 120) : undefined,
      align: s.align ? String(s.align).slice(0, 20) : 'start',
      overlay: Number.isFinite(Number(s.overlay)) ? Math.min(90, Math.max(0, Math.trunc(Number(s.overlay)))) : 40,
      published: s.published !== false
    },
    ['btn2Label', 'btn2Link', 'align']
  );
}

export function blogToFirestore(b) {
  return cleanOptionalStrings(
    {
      title: String(b.title || '').slice(0, 200),
      slug: String(b.slug || 'article').toLowerCase().replace(/[^a-z0-9-]+/g, '-').slice(0, 180),
      author: String(b.author || 'SMK Team').slice(0, 100),
      briefDescription: String(b.briefDescription || '').slice(0, 240),
      content: String(b.content || '').slice(0, 50000),
      featuredImage: String(b.featuredImage || '').slice(0, 250000),
      status: b.status === 'published' ? 'published' : 'draft',
      publishedAt: b.status === 'published' ? String(b.publishedAt || new Date().toISOString()) : undefined
    },
    ['publishedAt']
  );
}

/**
 * Fetches live site collections from Firestore.
 * Unauthenticated visitors query published documents only; signed-in cloud admins fetch all documents including drafts.
 */
export async function fetchCloudSiteData(defaultData, cloudSession = null, isCloudAdmin = false) {
  if (!isFirebaseConfigured()) return null;

  let activeToken = null;
  if (isCloudAdmin && cloudSession?.idToken) {
    const refreshed = await refreshCloudSession(cloudSession);
    activeToken = refreshed?.idToken || null;
  }

  const pubFilter = activeToken ? null : { field: 'published', value: true };
  const blogFilter = activeToken ? null : { field: 'status', value: 'published' };

  const [products, categories, services, slides, reviews, gallery, team, settingsDocs, blogs] = await Promise.all([
    runFirestoreQuery('products', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('categories', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('services', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('slides', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('reviews', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('gallery', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('team', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('settings', pubFilter, activeToken).catch(() => []),
    runFirestoreQuery('blogs', blogFilter, activeToken).catch(() => [])
  ]);

  const hasRemoteContent =
    settingsDocs.length > 0 ||
    products.length > 0 ||
    categories.length > 0 ||
    services.length > 0 ||
    slides.length > 0 ||
    reviews.length > 0 ||
    gallery.length > 0 ||
    team.length > 0 ||
    blogs.length > 0;

  if (!hasRemoteContent) {
    return { seeded: false, data: null };
  }

  let parsedSettings = null;
  const mainSettings = settingsDocs.find(s => s.id === 'main') || settingsDocs[0];
  if (mainSettings?.siteJson) {
    try {
      parsedSettings = JSON.parse(mainSettings.siteJson);
    } catch {
      parsedSettings = null;
    }
  }

  const filterFaq = faqArr =>
    (faqArr || defaultData.faq).filter(
      item => !/admin\s*(passcode|password|panel)|@Kisumu2010/i.test(`${item.question || ''} ${item.answer || ''}`)
    );

  return {
    seeded: true,
    data: {
      version: parsedSettings?.version || defaultData.version,
      site: parsedSettings?.site ? { ...defaultData.site, ...parsedSettings.site } : defaultData.site,
      about: parsedSettings?.about || defaultData.about,
      faq: filterFaq(parsedSettings?.faq),
      products: products.length > 0 ? products : defaultData.products,
      categories: categories.length > 0 ? categories.sort((a, b) => (a.order || 0) - (b.order || 0)) : defaultData.categories,
      services: services.length > 0 ? services.sort((a, b) => (a.order || 0) - (b.order || 0)) : defaultData.services,
      slides: slides.length > 0 ? slides : defaultData.slides,
      reviews: reviews.length > 0 ? reviews : defaultData.reviews,
      gallery: gallery.length > 0 ? gallery : defaultData.gallery,
      team: team.length > 0 ? team : defaultData.team,
      blogs: blogs.length > 0 ? blogs : [],
      blogsSeeded: true
    }
  };
}

export async function syncProductToCloud(product, session) {
  return commitFirestoreUpsert('products', product.id, productToFirestore(product), ALLOWED_PRODUCT_UPDATE, session);
}

export async function syncCategoryToCloud(category, session) {
  return commitFirestoreUpsert('categories', category.id, categoryToFirestore(category), ALLOWED_CATEGORY_UPDATE, session);
}

export async function syncSlideToCloud(slide, session) {
  return commitFirestoreUpsert('slides', slide.id, slideToFirestore(slide), ALLOWED_SLIDE_UPDATE, session);
}

export async function syncBlogToCloud(blog, session) {
  return commitFirestoreUpsert('blogs', blog.id, blogToFirestore(blog), ALLOWED_BLOG_UPDATE, session);
}

export async function deleteCloudDoc(collectionId, id, session) {
  return deleteFirestoreDoc(collectionId, id, session);
}

/**
 * Seeds current site data (products, categories, services, slides, reviews, gallery, team, blogs, settings)
 * into Firestore so all visitors see the live cloud dataset.
 */
export async function seedAllDataToCloud(siteData, session) {
  const tasks = [];
  const pushTask = (label, promise) => {
    tasks.push(
      promise.catch(err => {
        throw new Error(`${label}: ${err?.message || 'sync failed'}`);
      })
    );
  };

  for (const c of siteData.categories || []) {
    pushTask(`category "${c.name || c.id}"`, syncCategoryToCloud(c, session));
  }
  for (const p of siteData.products || []) {
    pushTask(`product "${p.name || p.id}"`, syncProductToCloud(p, session));
  }
  for (const s of siteData.services || []) {
    pushTask(
      `service "${s.title || s.id}"`,
      commitFirestoreUpsert(
        'services',
        s.id,
        {
          slug: s.slug || s.id,
          category: s.category,
          title: s.title,
          summary: s.summary,
          included: Array.isArray(s.included) ? s.included.slice(0, 10) : [],
          image: s.image,
          published: s.published !== false,
          order: Math.trunc(Number(s.order || 1))
        },
        ['slug', 'category', 'title', 'summary', 'included', 'image', 'published', 'order'],
        session
      )
    );
  }
  for (const sl of siteData.slides || []) {
    pushTask(`slide "${sl.headline || sl.id}"`, syncSlideToCloud(sl, session));
  }
  for (const r of siteData.reviews || []) {
    pushTask(
      `review "${r.name || r.id}"`,
      commitFirestoreUpsert(
        'reviews',
        r.id,
        cleanOptionalStrings(
          {
            name: r.name,
            car: r.car,
            service: r.service,
            rating: Math.trunc(Number(r.rating || 5)),
            text: r.text,
            date: r.date || '2026',
            photo: r.photo || undefined,
            published: r.published !== false,
            sampleItem: Boolean(r.sampleItem ?? r.isSample)
          },
          ['photo']
        ),
        ['name', 'car', 'service', 'rating', 'text', 'date', 'photo', 'published', 'sampleItem'],
        session
      )
    );
  }
  for (const g of siteData.gallery || []) {
    pushTask(
      `gallery "${g.id}"`,
      commitFirestoreUpsert(
        'gallery',
        g.id,
        {
          image: g.image,
          caption: g.caption,
          category: g.category,
          published: g.published !== false
        },
        ['image', 'caption', 'category', 'published'],
        session
      )
    );
  }
  for (const t of siteData.team || []) {
    pushTask(
      `team "${t.name || t.id}"`,
      commitFirestoreUpsert(
        'team',
        t.id,
        cleanOptionalStrings(
          {
            name: t.name,
            role: t.role,
            photo: t.photo,
            link: t.link || undefined,
            sampleItem: Boolean(t.sampleItem ?? t.isSample),
            published: t.published !== false
          },
          ['link']
        ),
        ['name', 'role', 'photo', 'link', 'sampleItem', 'published'],
        session
      )
    );
  }
  for (const b of siteData.blogs || []) {
    pushTask(`blog "${b.title || b.id}"`, syncBlogToCloud(b, session));
  }

  const settingsPayload = {
    version: siteData.version || 2,
    site: { ...siteData.site, adminHash: '' },
    about: siteData.about,
    faq: siteData.faq
  };
  pushTask(
    'site settings',
    commitFirestoreUpsert(
      'settings',
      'main',
      {
        siteJson: JSON.stringify(settingsPayload).slice(0, 59900),
        published: true
      },
      ['siteJson', 'published'],
      session
    )
  );

  const results = await Promise.allSettled(tasks);
  const failures = results.filter(r => r.status === 'rejected').map(r => r.reason?.message || 'Sync error');
  if (failures.length > 0) {
    throw new Error(failures[0]);
  }
  return true;
}
