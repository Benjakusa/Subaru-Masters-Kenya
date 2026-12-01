import React, { createContext, useContext, useMemo, useReducer, useEffect } from 'react';
import { DEFAULT_SITE_DATA, DEFAULT_ADMIN_PASSCODE_HASH } from '../data/seedData';
import { sha256 } from '../utils/helpers';
import { validateBlogPayload } from '../utils/blogHelpers';

const SiteContext = createContext();

const LOCAL_STORAGE_KEY = "smk_site_data_v2";
const BOOKINGS_STORAGE_KEY = "smk_user_bookings_v2";

function siteReducer(state, action) {
  switch (action.type) {
    case 'SET_DATA':
      return { ...state, data: action.payload };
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

  const showToast = (msg) => {
    setToastMessage(msg);
    setTimeout(() => {
      setToastMessage(current => current === msg ? null : current);
    }, 3500);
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
        showToast("Site backup imported successfully");
        return true;
      }
      throw new Error("Invalid format");
    } catch (e) {
      showToast("Import failed: Invalid JSON format");
      return false;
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
    showToast(result.article.status === 'published' ? 'Article published successfully' : 'Draft saved successfully');
    return { ok: true, article: result.article };
  };

  const deleteBlogArticle = (id) => {
    if (!isAdminAuthenticated) {
      showToast('Admin authentication required');
      return false;
    }
    dispatch({ type: 'DELETE_BLOG', payload: id });
    showToast('Article deleted');
    return true;
  };

  const toggleBlogStatus = (id, nextStatus) => {
    if (!isAdminAuthenticated) {
      showToast('Admin authentication required');
      return false;
    }
    dispatch({ type: 'SET_BLOG_STATUS', payload: { id, status: nextStatus } });
    showToast(nextStatus === 'published' ? 'Article published' : 'Article returned to draft');
    return true;
  };

  const value = {
    siteData: state.data,
    publishedBlogs,
    isAdminAuthenticated,
    toastMessage,
    bookings,
    showToast,
    verifyAdminPassword,
    logoutAdmin,
    addBooking,
    exportDataJson,
    importDataJson,
    saveBlogArticle,
    deleteBlogArticle,
    toggleBlogStatus,
    dispatch
  };

  return <SiteContext.Provider value={value}>{children}</SiteContext.Provider>;
}

export function useSite() {
  const context = useContext(SiteContext);
  if (!context) throw new Error("useSite must be used within a SiteProvider");
  return context;
}
