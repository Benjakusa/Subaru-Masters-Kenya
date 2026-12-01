import React from 'react';
import { HashRouter, Routes, Route } from 'react-router-dom';
import { SiteProvider } from './context/SiteContext';
import { Navbar } from './components/Navbar';
import { Footer, WhatsAppBubble } from './components/Footer';
import { MobileBottomNav } from './components/MobileBottomNav';
import { Toast } from './components/Toast';

import { Home } from './pages/Home';
import { About } from './pages/About';
import { Services } from './pages/Services';
import { Parts } from './pages/Parts';
import { Reviews } from './pages/Reviews';
import { Contact } from './pages/Contact';
import { Admin } from './pages/Admin';

export function App() {
  return (
    <SiteProvider>
      <HashRouter>
        <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
          <Navbar />
          <main style={{ flex: 1 }}>
            <Routes>
              <Route path="/" element={<Home />} />
              <Route path="/about" element={<About />} />
              <Route path="/services" element={<Services />} />
              <Route path="/parts" element={<Parts />} />
              <Route path="/reviews" element={<Reviews />} />
              <Route path="/contact" element={<Contact />} />
              <Route path="/admin" element={<Admin />} />
            </Routes>
          </main>
          <Footer />
          <WhatsAppBubble />
          <MobileBottomNav />
          <Toast />
        </div>
      </HashRouter>
    </SiteProvider>
  );
}

export default App;
