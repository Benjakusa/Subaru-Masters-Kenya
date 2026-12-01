import React, { useEffect } from 'react';
import { HashRouter, Routes, Route, useLocation } from 'react-router-dom';
import { SiteProvider } from './context/SiteContext';
import { Navbar } from './components/Navbar';
import { Footer, WhatsAppBubble } from './components/Footer';
import { MobileBottomNav } from './components/MobileBottomNav';
import { PageLoader } from './components/PageLoader';
import { Toast } from './components/Toast';
import { useSpringSystem } from './utils/springSystem';

import { Home } from './pages/Home';
import { About } from './pages/About';
import { Services } from './pages/Services';
import { Parts } from './pages/Parts';
import { Reviews } from './pages/Reviews';
import { BlogArticle } from './pages/BlogArticle';
import { Contact } from './pages/Contact';
import { Admin } from './pages/Admin';

function AppLayout() {
  const location = useLocation();

  useEffect(() => {
    if (!location.hash) {
      window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
    }
  }, [location.pathname, location.search, location.hash]);

  useEffect(() => {
    const handleInternalLinkClick = e => {
      const anchor = e.target?.closest?.('a[href^="#/"]');
      if (!anchor) return;
      const href = anchor.getAttribute('href') || '';
      // Skip links that target a specific in-page section hash (e.g. #/reviews#blog-section)
      if ((href.match(/#/g) || []).length > 1) return;
      window.scrollTo({ top: 0, left: 0, behavior: 'smooth' });
    };
    document.addEventListener('click', handleInternalLinkClick);
    return () => document.removeEventListener('click', handleInternalLinkClick);
  }, []);

  useSpringSystem(location.pathname + location.search);

  return (
    <div className="app-shell">
      <Navbar />
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/about" element={<About />} />
          <Route path="/services" element={<Services />} />
          <Route path="/parts" element={<Parts />} />
          <Route path="/reviews" element={<Reviews />} />
          <Route path="/blog/:slug" element={<BlogArticle />} />
          <Route path="/contact" element={<Contact />} />
          <Route path="/admin" element={<Admin />} />
        </Routes>
      </main>
      <Footer />
      <WhatsAppBubble />
      <MobileBottomNav />
      <Toast />
    </div>
  );
}

export function App() {
  return (
    <SiteProvider>
      <PageLoader />
      <HashRouter>
        <AppLayout />
      </HashRouter>
    </SiteProvider>
  );
}

export default App;
