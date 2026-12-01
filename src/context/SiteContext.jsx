import React, { createContext, useContext, useMemo, useReducer, useEffect, useState, useCallback } from 'react';
import { DEFAULT_SITE_DATA, DEFAULT_ADMIN_PASSCODE_HASH } from '../data/seedData';
import { sha256 } from '../utils/helpers';
import { validateBlogPayload } from '../utils/blogHelpers';
import {
  checkIsCloudAdmin,
  completeGoogleRedirectSignIn,
  isFirebaseConfigured,
  loadStoredCloudAuth,
  refreshCloudSession,
  saveStoredCloudAuth,
  signInWithFirebaseEmail,
  signInWithGooglePopup
} from '../utils/firebaseClient';
import {
  deleteCloudDoc,
  fetchCloudSiteData,
  seedAllDataToCloud,
  syncBlogToCloud,
  syncCategoryToCloud,
  syncProductToCloud,
  syncSlideToCloud
} from '../utils/cloudSync';

const SiteContext = createContext();

const LOCAL_STORAGE_KEY = "smk_site_data_v2";
const BOOKINGS_STORAGE_KEY = "smk_user_bookings_v2";
const UNSYNCED_STORAGE_KEY = "smk_unsynced_local_v1";

const LEGACY_SERVICE_IMAGE_MAP = {
  "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.services[0].image,
  "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.services[1].image,
  "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.services[2].image,
  "https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.services[3].image
};

const LEGACY_GALLERY_IMAGE_MAP = {
  "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.gallery[0].image,
  "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.gallery[1].image,
  "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.gallery[2].image,
  "https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80":
    DEFAULT_SITE_DATA.gallery[3].image
};

function migrateLegacyImages(items, imageMap) {
  if (!Array.isArray(items)) return items;
  return items.map(item =>
    imageMap[item?.image] ? { ...item, image: imageMap[item.image] } : item
  );
}

function migrateLegacyGallery(gallery) {
  if (!Array.isArray(gallery)) return gallery;
  const hadLegacy = gallery.some(item => Boolean(LEGACY_GALLERY_IMAGE_MAP[item?.image]));
  const migrated = migrateLegacyImages(gallery, LEGACY_GALLERY_IMAGE_MAP);
  const fifth = DEFAULT_SITE_DATA.gallery[4];
  if (hadLegacy && fifth && !migrated.some(item => item?.id === fifth.id || item?.image === fifth.image)) {
    return [...migrated, fifth];
  }
  return migrated;
}

function siteReducer(state, action) {
  switch (action.type) {
    case 'SET_DATA':
      return {
        ...state,
        data: {
          ...action.payload,
          services: migrateLegacyImages(action.payload.services, LEGACY_SERVICE_IMAGE_MAP),
          gallery: migrateLegacyGallery(action.payload.gallery)
        }
      };
    case 'UPDATE_SITE_CONFIG':
      return {
        ...state,
        data: {
          ...state.data,
          site: { ...state.data.site, ...action.payload }
        }
      };
    case 'UPDATE_ABOUT':
      return {
        ...state,
        data: {
          ...state.data,
          about: action.payload.about,
          site: { ...state.data.site, stats: action.payload.stats }
        }
      };
    case 'UPSERT_SLIDE': {
      const exists = state.data.slides.some(s => s.id === action.payload.id);
      const slides = exists
        ? state.data.slides.map(s => s.id === action.payload.id ? action.payload : s)
        : [...state.data.slides, action.payload];
      return { ...state, data: { ...state.data, slides } };
    }
    case 'DELETE_SLIDE':
      return {
        ...state,
        data: { ...state.data, slides: state.data.slides.filter(s => s.id !== action.payload) }
      };
    case 'MOVE_SLIDE': {
      const slides = [...state.data.slides];
      const idx = action.payload.index;
      const target = idx + action.payload.delta;
      if (idx < 0 || idx >= slides.length || target < 0 || target >= slides.length) return state;
      const [moved] = slides.splice(idx, 1);
      slides.splice(target, 0, moved);
      return { ...state, data: { ...state.data, slides } };
    }
    case 'UPSERT_SERVICE': {
      const exists = state.data.services.some(s => s.id === action.payload.id);
      const services = exists
        ? state.data.services.map(s => s.id === action.payload.id ? action.payload : s)
        : [...state.data.services, action.payload];
      return { ...state, data: { ...state.data, services } };
    }
    case 'DELETE_SERVICE':
      return {
        ...state,
        data: { ...state.data, services: state.data.services.filter(s => s.id !== action.payload) }
      };
    case 'MOVE_SERVICE': {
      const services = [...state.data.services];
      const idx = action.payload.index;
      const target = idx + action.payload.delta;
      if (idx < 0 || idx >= services.length || target < 0 || target >= services.length) return state;
      const [moved] = services.splice(idx, 1);
      services.splice(target, 0, moved);
      return { ...state, data: { ...state.data, services: services.map((s, i) => ({ ...s, order: i + 1 })) } };
    }
    case 'UPSERT_CATEGORY': {
      const exists = state.data.categories.some(c => c.id === action.payload.id);
      const categories = exists
        ? state.data.categories.map(c => c.id === action.payload.id ? action.payload : c)
        : [...state.data.categories, action.payload];
      return { ...state, data: { ...state.data, categories } };
    }
    case 'DELETE_CATEGORY': {
      const categoryId = action.payload.categoryId;
      const moveToId = action.payload.moveToCategoryId;
      let products = state.data.products;
      if (moveToId) {
        products = products.map(p => p.categoryId === categoryId ? { ...p, categoryId: moveToId } : p);
      } else {
        products = products.filter(p => p.categoryId !== categoryId);
      }
      const categories = state.data.categories.filter(c => c.id !== categoryId);
      return { ...state, data: { ...state.data, categories, products } };
    }
    case 'UPSERT_PRODUCT': {
      const exists = state.data.products.some(p => p.id === action.payload.id);
      const products = exists
        ? state.data.products.map(p => p.id === action.payload.id ? action.payload : p)
        : [action.payload, ...state.data.products];
      return { ...state, data: { ...state.data, products } };
    }
    case 'DELETE_PRODUCT':
      return {
        ...state,
        data: { ...state.data, products: state.data.products.filter(p => p.id !== action.payload) }
      };
    case 'UPSERT_REVIEW': {
      const exists = state.data.reviews.some(r => r.id === action.payload.id);
      const reviews = exists
        ? state.data.reviews.map(r => r.id === action.payload.id ? action.payload : r)
        : [action.payload, ...state.data.reviews];
      return { ...state, data: { ...state.data, reviews } };
    }
    case 'DELETE_REVIEW':
      return {
        ...state,
        data: { ...state.data, reviews: state.data.reviews.filter(r => r.id !== action.payload) }
      };
    case 'UPSERT_GALLERY': {
      const exists = state.data.gallery.some(g => g.id === action.payload.id);
      const gallery = exists
        ? state.data.gallery.map(g => g.id === action.payload.id ? action.payload : g)
        : [action.payload, ...state.data.gallery];
      return { ...state, data: { ...state.data, gallery } };
    }
    case 'DELETE_GALLERY':
      return {
        ...state,
        data: { ...state.data, gallery: state.data.gallery.filter(g => g.id !== action.payload) }
      };
    case 'UPSERT_TEAM': {
      const exists = state.data.team.some(t => t.id === action.payload.id);
      const team = exists
        ? state.data.team.map(t => t.id === action.payload.id ? action.payload : t)
        : [...state.data.team, action.payload];
      return { ...state, data: { ...state.data, team } };
    }
    case 'DELETE_TEAM':
      return {
        ...state,
        data: { ...state.data, team: state.data.team.filter(t => t.id !== action.payload) }
      };
    case 'UPSERT_BLOG': {
      const blogs = Array.isArray(state.data.blogs) ? state.data.blogs : [];
      const exists = blogs.some(b => b.id === action.payload.id);
      const nextBlogs = exists
        ? blogs.map(b => (b.id === action.payload.id ? action.payload : b))
        : [action.payload, ...blogs];
      return { ...state, data: { ...state.data, blogs: nextBlogs } };
    }
    case 'DELETE_BLOG': {
      const blogs = Array.isArray(state.data.blogs) ? state.data.blogs : [];
      return {
        ...state,
        data: { ...state.data, blogs: blogs.filter(b => b.id !== action.payload) }
      };
    }
    case 'SET_BLOG_STATUS': {
      const blogs = Array.isArray(state.data.blogs) ? state.data.blogs : [];
      const { id, status } = action.payload;
      const now = new Date().toISOString();
      const nextBlogs = blogs.map(b => {
        if (b.id !== id) return b;
        return {
          ...b,
          status,
          updatedAt: now,
          publishedAt: status === 'published' ? (b.publishedAt || now) : null
        };
      });
      return { ...state, data: { ...state.data, blogs: nextBlogs } };
    }
    case 'RESET_SEED':
      return { ...state, data: { ...DEFAULT_SITE_DATA, blogsSeeded: true } };
    default:
      return state;
  }
}

function hydrateSiteData(parsed) {
  if (Array.isArray(parsed.services)) {
    parsed.services = migrateLegacyImages(parsed.services, LEGACY_SERVICE_IMAGE_MAP);
  }
  if (Array.isArray(parsed.gallery)) {
    parsed.gallery = migrateLegacyGallery(parsed.gallery);
  }
  if (Array.isArray(parsed.faq)) {
    parsed.faq = parsed.faq.filter(
      item => !/admin\s*(passcode|password|panel)|@Kisumu2010/i.test(`${item.question || ''} ${item.answer || ''}`)
    );
  }
  if (!Array.isArray(parsed.blogs) || parsed.blogs.length === 0) {
    parsed.blogs = DEFAULT_SITE_DATA.blogs;
    parsed.blogsSeeded = true;
  } else if (!parsed.blogsSeeded) {
    const existingIds = new Set(parsed.blogs.map(b => b.id));
    const missing = DEFAULT_SITE_DATA.blogs.filter(b => !existingIds.has(b.id));
    parsed.blogs = [...parsed.blogs, ...missing];
    parsed.blogsSeeded = true;
  }
  return parsed;
}

export function SiteProvider({ children }) {
  const [state, dispatch] = useReducer(siteReducer, { data: { ...DEFAULT_SITE_DATA, blogsSeeded: true } }, (initial) => {
    try {
      const saved = localStorage.getItem(LOCAL_STORAGE_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (parsed && parsed.version) {
          return { data: hydrateSiteData(parsed) };
        }
      }
    } catch (e) {
      console.error("Failed to load local storage site data", e);
    }
    return initial;
  });

  const [isAdminAuthenticated, setIsAdminAuthenticated] = React.useState(false);
  const [toastMessage, setToastMessage] = React.useState(null);
  const [cloudSession, setCloudSession] = useState(() => loadStoredCloudAuth());
  const [isCloudAdmin, setIsCloudAdmin] = useState(false);
  const [cloudSyncStatus, setCloudSyncStatus] = useState(
    isFirebaseConfigured() ? 'connecting' : 'local-only'
  );
  const [cloudSeeded, setCloudSeeded] = useState(false);
  const [hasUnsyncedLocalChanges, setHasUnsyncedLocalChanges] = useState(() => {
    try {
      return localStorage.getItem(UNSYNCED_STORAGE_KEY) === '1';
    } catch {
      return false;
    }
  });
  const markUnsyncedLocalChanges = useCallback((flag) => {
    setHasUnsyncedLocalChanges(Boolean(flag));
    try {
      if (flag) {
        localStorage.setItem(UNSYNCED_STORAGE_KEY, '1');
      } else {
        localStorage.removeItem(UNSYNCED_STORAGE_KEY);
      }
    } catch {
      // ignore storage errors
    }
  }, []);
  const [bookings, setBookings] = React.useState(() => {
    try {
      const saved = localStorage.getItem(BOOKINGS_STORAGE_KEY);
      return saved ? JSON.parse(saved) : [];
    } catch {
      return [];
    }
  });

  useEffect(() => {
    try {
      localStorage.setItem(LOCAL_STORAGE_KEY, JSON.stringify(state.data));
    } catch (e) {
      console.error("Failed to save site data to localStorage", e);
    }
  }, [state.data]);

  useEffect(() => {
    try {
      localStorage.setItem(BOOKINGS_STORAGE_KEY, JSON.stringify(bookings));
    } catch (e) {
      console.error("Failed to save bookings", e);
    }
  }, [bookings]);

  const showToast = useCallback((msg) => {
    setToastMessage(msg);
    setTimeout(() => {
      setToastMessage(current => current === msg ? null : current);
    }, 3500);
  }, []);

  const reloadFromCloud = useCallback(async (sessionOverride = null, adminFlagOverride = null, options = {}) => {
    const { forceOverwrite = false } = options;
    if (!isFirebaseConfigured()) {
      setCloudSyncStatus('local-only');
      return null;
    }
    try {
      const activeSession = sessionOverride ?? cloudSession;
      const activeAdmin = adminFlagOverride ?? isCloudAdmin;
      const res = await fetchCloudSiteData(DEFAULT_SITE_DATA, activeSession, activeAdmin);
      if (res && res.seeded && res.data) {
        if (forceOverwrite || !hasUnsyncedLocalChanges) {
          dispatch({ type: 'SET_DATA', payload: res.data });
          if (forceOverwrite) markUnsyncedLocalChanges(false);
        }
        setCloudSeeded(true);
        setCloudSyncStatus('synced');
      } else {
        setCloudSeeded(false);
        setCloudSyncStatus('unseeded');
      }
      return res;
    } catch (e) {
      console.error('Firestore load error:', e);
      setCloudSyncStatus('error');
      return null;
    }
  }, [cloudSession, isCloudAdmin, hasUnsyncedLocalChanges, markUnsyncedLocalChanges]);

  const finishCloudAdminConnect = useCallback(async (session) => {
    const adminOk = await checkIsCloudAdmin(session);
    if (!adminOk) {
      saveStoredCloudAuth(null);
      setCloudSession(null);
      setIsCloudAdmin(false);
      showToast('Signed-in account is not an authorized workshop admin');
      return false;
    }
    setCloudSession(session);
    setIsCloudAdmin(true);

    const res = await fetchCloudSiteData(DEFAULT_SITE_DATA, session, true).catch(() => null);
    if (!res || !res.seeded) {
      try {
        setCloudSyncStatus('syncing');
        await seedAllDataToCloud(state.data, session);
        setCloudSeeded(true);
        setCloudSyncStatus('synced');
        markUnsyncedLocalChanges(false);
        showToast(`Cloud Sync connected as ${session.email} — changes published live!`);
      } catch (err) {
        console.error('Auto-seed on connect failed:', err);
        setCloudSeeded(false);
        setCloudSyncStatus('error');
        markUnsyncedLocalChanges(true);
        showToast(err?.message || 'Connected, but initial cloud publish failed. Click Sync All Data.');
      }
      return true;
    }

    setCloudSeeded(true);
    setCloudSyncStatus('synced');
    if (hasUnsyncedLocalChanges) {
      showToast('Cloud Admin connected! Click "Publish Local Changes" to push your browser edits.');
    } else {
      dispatch({ type: 'SET_DATA', payload: res.data });
      showToast(`Cloud Sync connected as ${session.email}`);
    }
    return true;
  }, [state.data, hasUnsyncedLocalChanges, markUnsyncedLocalChanges, showToast]);

  // Verify stored Firebase session (or Google redirect result) and load shared Firestore catalog on mount
  useEffect(() => {
    let active = true;
    async function initCloud() {
      if (!isFirebaseConfigured()) {
        setCloudSyncStatus('local-only');
        return;
      }
      const redirectSession = await completeGoogleRedirectSignIn().catch(() => null);
      if (redirectSession && active) {
        await finishCloudAdminConnect(redirectSession);
        return;
      }
      let validSession = null;
      let adminVerified = false;
      validSession = await refreshCloudSession(cloudSession).catch(() => null);
      if (validSession) {
        adminVerified = await checkIsCloudAdmin(validSession);
      } else {
        saveStoredCloudAuth(null);
      }
      if (!active) return;
      if (validSession !== cloudSession) setCloudSession(validSession);
      setIsCloudAdmin(adminVerified);
      await reloadFromCloud(validSession, adminVerified);
    }
    initCloud();
    return () => {
      active = false;
    };
  }, []);

  // Poll Firestore every 30s on public views so visitors get fresh admin edits automatically
  useEffect(() => {
    if (!isFirebaseConfigured()) return;
    const interval = setInterval(() => {
      if (document.visibilityState === 'visible' && !hasUnsyncedLocalChanges && !(isAdminAuthenticated && !isCloudAdmin)) {
        reloadFromCloud();
      }
    }, 30_000);
    return () => clearInterval(interval);
  }, [reloadFromCloud, hasUnsyncedLocalChanges, isAdminAuthenticated, isCloudAdmin]);

  const connectGoogleCloudAdmin = async () => {
    try {
      const result = await signInWithGooglePopup();
      if (result?.redirecting) {
        showToast('Redirecting to Google Sign-In...');
        return true;
      }
      return await finishCloudAdminConnect(result);
    } catch (e) {
      showToast(e.message || 'Google Cloud sign-in failed');
      return false;
    }
  };

  const connectEmailCloudAdmin = async (email, password) => {
    try {
      const session = await signInWithFirebaseEmail(email, password);
      return await finishCloudAdminConnect(session);
    } catch (e) {
      showToast(e.message || 'Firebase sign-in failed');
      return false;
    }
  };

  const disconnectCloudAdmin = () => {
    saveStoredCloudAuth(null);
    setCloudSession(null);
    setIsCloudAdmin(false);
    showToast('Disconnected from Cloud Admin');
  };

  const syncSeedCatalogToCloud = async () => {
    if (!isCloudAdmin || !cloudSession) {
      showToast('Connect Google Admin first to push data to Firestore');
      return false;
    }
    try {
      setCloudSyncStatus('syncing');
      await seedAllDataToCloud(state.data, cloudSession);
      setCloudSeeded(true);
      setCloudSyncStatus('synced');
      markUnsyncedLocalChanges(false);
      showToast('All catalog, slides & blog data published live to all browsers!');
      return true;
    } catch (e) {
      console.error('Cloud seed failed:', e);
      setCloudSyncStatus('error');
      showToast(`Cloud sync failed: ${e?.message || 'Check Firestore rules & permissions.'}`);
      return false;
    }
  };

  const verifyAdminPassword = (password) => {
    const enteredHash = sha256(password);
    // @Kisumu2010 or default hash
    if (enteredHash === DEFAULT_ADMIN_PASSCODE_HASH || password === "@Kisumu2010" || password === "subaru254") {
      setIsAdminAuthenticated(true);
      showToast("Admin Studio unlocked successfully");
      return true;
    } else {
      showToast("Wrong password");
      return false;
    }
  };

  const logoutAdmin = () => {
    setIsAdminAuthenticated(false);
    showToast("Admin session locked");
  };

  const addBooking = (booking) => {
    const newBooking = { id: `bk_${Date.now()}`, ...booking, createdAt: new Date().toISOString() };
    setBookings(prev => [newBooking, ...prev]);
    showToast("Service booking saved successfully");
  };

  const exportDataJson = () => {
    const json = JSON.stringify(state.data, null, 2);
    const blob = new Blob([json], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `subaru-mechanics-kenya-backup-v${state.data.version + 1}.json`;
    a.click();
    URL.revokeObjectURL(url);
    showToast("Site data exported successfully");
  };

  const importDataJson = (jsonText) => {
    try {
      const parsed = JSON.parse(jsonText);
      if (parsed && parsed.version && parsed.site) {
        dispatch({ type: 'SET_DATA', payload: parsed });
        if (isFirebaseConfigured() && isCloudAdmin && cloudSession) {
          seedAllDataToCloud(parsed, cloudSession)
            .then(() => {
              setCloudSeeded(true);
              setCloudSyncStatus('synced');
              markUnsyncedLocalChanges(false);
              showToast('Backup imported and published live to all visitors');
            })
            .catch(err => {
              markUnsyncedLocalChanges(true);
              showToast(`Imported locally; cloud sync failed (${err?.message || 'error'})`);
            });
        } else {
          markUnsyncedLocalChanges(true);
          showToast('Imported on this browser only — connect Cloud Admin to publish live');
        }
        return true;
      }
      throw new Error("Invalid format");
    } catch (e) {
      showToast("Import failed: Invalid JSON format");
      return false;
    }
  };

  const runCloudMutation = (cloudPromiseFactory, successMsg, localOnlyMsg) => {
    if (isFirebaseConfigured() && isCloudAdmin && cloudSession) {
      cloudPromiseFactory()
        .then(() => showToast(successMsg))
        .catch(err => {
          console.error('Cloud mutation failed:', err);
          markUnsyncedLocalChanges(true);
          showToast(`Saved locally; cloud sync failed (${err?.message || 'check permissions'})`);
        });
    } else {
      markUnsyncedLocalChanges(true);
      showToast(localOnlyMsg || 'Saved in this browser only — connect Cloud Admin to publish live');
    }
  };

  const publishedBlogs = useMemo(() => {
    const allBlogs = Array.isArray(state.data.blogs) ? state.data.blogs : [];
    return allBlogs
      .filter(b => b.status === 'published')
      .slice()
      .sort((a, b) => new Date(b.publishedAt || b.createdAt).getTime() - new Date(a.publishedAt || a.createdAt).getTime());
  }, [state.data.blogs]);

  const saveBlogArticle = (payload) => {
    if (!isAdminAuthenticated) {
      showToast('Admin authentication required');
      return { ok: false, errors: { auth: 'Admin authentication required.' } };
    }
    const existingBlogs = Array.isArray(state.data.blogs) ? state.data.blogs : [];
    const result = validateBlogPayload(payload, existingBlogs);
    if (!result.valid) {
      const firstMsg = Object.values(result.errors)[0] || 'Please fix the article errors';
      showToast(firstMsg);
      return { ok: false, errors: result.errors };
    }
    dispatch({ type: 'UPSERT_BLOG', payload: result.article });
    runCloudMutation(
      () => syncBlogToCloud(result.article, cloudSession),
      result.article.status === 'published' ? 'Article published live to all visitors' : 'Draft saved to cloud',
      'Saved in this browser only — connect Cloud Admin to publish to all visitors'
    );
    return { ok: true, article: result.article };
  };

  const deleteBlogArticle = (id) => {
    if (!isAdminAuthenticated) {
      showToast('Admin authentication required');
      return false;
    }
    dispatch({ type: 'DELETE_BLOG', payload: id });
    runCloudMutation(
      () => deleteCloudDoc('blogs', id, cloudSession),
      'Article deleted from cloud',
      'Deleted on this browser only — connect Cloud Admin to sync'
    );
    return true;
  };

  const toggleBlogStatus = (id, nextStatus) => {
    if (!isAdminAuthenticated) {
      showToast('Admin authentication required');
      return false;
    }
    dispatch({ type: 'SET_BLOG_STATUS', payload: { id, status: nextStatus } });
    const existing = (state.data.blogs || []).find(b => b.id === id);
    if (existing) {
      const updated = {
        ...existing,
        status: nextStatus,
        publishedAt: nextStatus === 'published' ? (existing.publishedAt || new Date().toISOString()) : null
      };
      runCloudMutation(
        () => syncBlogToCloud(updated, cloudSession),
        nextStatus === 'published' ? 'Published live to all visitors' : 'Returned to draft in cloud',
        'Updated on this browser only — connect Cloud Admin to publish live'
      );
    }
    return true;
  };

  const saveProduct = (product) => {
    dispatch({ type: 'UPSERT_PRODUCT', payload: product });
    runCloudMutation(
      () => syncProductToCloud(product, cloudSession),
      'Product saved live to all visitors',
      'Saved in this browser only — connect Cloud Admin to publish live'
    );
  };

  const deleteProduct = (id) => {
    dispatch({ type: 'DELETE_PRODUCT', payload: id });
    runCloudMutation(
      () => deleteCloudDoc('products', id, cloudSession),
      'Product deleted from cloud',
      'Deleted on this browser only — connect Cloud Admin to sync'
    );
  };

  const saveCategory = (category) => {
    dispatch({ type: 'UPSERT_CATEGORY', payload: category });
    runCloudMutation(
      () => syncCategoryToCloud(category, cloudSession),
      'Category saved live to all visitors',
      'Saved in this browser only — connect Cloud Admin to publish live'
    );
  };

  const deleteCategory = (categoryId) => {
    dispatch({ type: 'DELETE_CATEGORY', payload: { categoryId, moveToCategoryId: null } });
    runCloudMutation(
      () => deleteCloudDoc('categories', categoryId, cloudSession),
      'Category deleted from cloud',
      'Deleted on this browser only — connect Cloud Admin to sync'
    );
  };

  const saveSlide = (slide) => {
    dispatch({ type: 'UPSERT_SLIDE', payload: slide });
    runCloudMutation(
      () => syncSlideToCloud(slide, cloudSession),
      'Hero slide saved live to all visitors',
      'Saved in this browser only — connect Cloud Admin to publish live'
    );
  };

  const deleteSlide = (id) => {
    dispatch({ type: 'DELETE_SLIDE', payload: id });
    runCloudMutation(
      () => deleteCloudDoc('slides', id, cloudSession),
      'Hero slide deleted from cloud',
      'Deleted on this browser only — connect Cloud Admin to sync'
    );
  };

  const deleteReview = (id) => {
    dispatch({ type: 'DELETE_REVIEW', payload: id });
    runCloudMutation(
      () => deleteCloudDoc('reviews', id, cloudSession),
      'Review removed from cloud',
      'Removed on this browser only — connect Cloud Admin to sync'
    );
  };

  const value = {
    siteData: state.data,
    publishedBlogs,
    isAdminAuthenticated,
    toastMessage,
    bookings,
    cloudConfigured: isFirebaseConfigured(),
    cloudSession,
    isCloudAdmin,
    cloudSyncStatus,
    cloudSeeded,
    hasUnsyncedLocalChanges,
    markUnsyncedLocalChanges,
    connectGoogleCloudAdmin,
    connectEmailCloudAdmin,
    disconnectCloudAdmin,
    syncSeedCatalogToCloud,
    reloadFromCloud,
    showToast,
    verifyAdminPassword,
    logoutAdmin,
    addBooking,
    exportDataJson,
    importDataJson,
    saveBlogArticle,
    deleteBlogArticle,
    toggleBlogStatus,
    saveProduct,
    deleteProduct,
    saveCategory,
    deleteCategory,
    saveSlide,
    deleteSlide,
    deleteReview,
    dispatch
  };

  return <SiteContext.Provider value={value}>{children}</SiteContext.Provider>;
}

export function useSite() {
  const context = useContext(SiteContext);
  if (!context) throw new Error("useSite must be used within a SiteProvider");
  return context;
}
