import React, { useEffect, useRef, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { buildWhatsAppUrl } from '../utils/helpers';
import { Icon } from './Icon';
import smkLogo from '../assets/smk-logo.png';

export function WhatsAppVectorIcon({ tint = '#FFFFFF', size = 20 }) {
  return (
    <svg
      aria-hidden="true"
      className="ui-icon"
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
    >
      <path
        d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"
        stroke={tint}
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

const DROPDOWN_GROUPS = [
  {
    id: 'who-we-are',
    label: 'Who We Are',
    items: [
      { path: '/about', label: 'About Us', icon: 'info' },
      { path: '/services', label: 'Services & FAQ', icon: 'wrench' }
    ]
  },
  {
    id: 'shop-services',
    label: 'Shop & Services',
    items: [
      { path: '/parts', label: 'Spare Parts', icon: 'package' },
      { path: '/reviews', label: 'Reviews & Blogs', icon: 'star' }
    ]
  }
];

export function Navbar() {
  const { siteData, isAdminAuthenticated } = useSite();
  const site = siteData.site;
  const location = useLocation();
  const navRef = useRef(null);
  const triggerRefs = useRef({});
  const menuRefs = useRef({});

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [openDesktopDropdown, setOpenDesktopDropdown] = useState(null);
  const [openMobileGroups, setOpenMobileGroups] = useState({
    'who-we-are': true,
    'shop-services': true
  });

  useEffect(() => {
    setMobileMenuOpen(false);
    setOpenDesktopDropdown(null);
  }, [location.pathname]);

  useEffect(() => {
    const handleOutside = e => {
      if (navRef.current && !navRef.current.contains(e.target)) {
        setOpenDesktopDropdown(null);
      }
    };
    const handleKey = e => {
      if (e.key === 'Escape') {
        if (openDesktopDropdown && triggerRefs.current[openDesktopDropdown]) {
          triggerRefs.current[openDesktopDropdown].focus();
        }
        setOpenDesktopDropdown(null);
        setMobileMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    document.addEventListener('keydown', handleKey);
    return () => {
      document.removeEventListener('mousedown', handleOutside);
      document.removeEventListener('keydown', handleKey);
    };
  }, [openDesktopDropdown]);

  const isRouteActive = path =>
    path === '/' ? location.pathname === '/' : location.pathname.startsWith(path);

  const toggleMobileGroup = groupId => {
    setOpenMobileGroups(prev => ({ ...prev, [groupId]: !prev[groupId] }));
  };

  const handleDropdownKeyDown = (groupId, e) => {
    const menuEl = menuRefs.current[groupId];
    const items = menuEl ? Array.from(menuEl.querySelectorAll('[role="menuitem"]')) : [];

    if (e.key === 'ArrowDown') {
      e.preventDefault();
      if (openDesktopDropdown !== groupId) {
        setOpenDesktopDropdown(groupId);
        setTimeout(() => items[0]?.focus(), 20);
        return;
      }
      const idx = items.indexOf(document.activeElement);
      const next = items[(idx + 1) % items.length];
      next?.focus();
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      if (openDesktopDropdown !== groupId) {
        setOpenDesktopDropdown(groupId);
        setTimeout(() => items[items.length - 1]?.focus(), 20);
        return;
      }
      const idx = items.indexOf(document.activeElement);
      const prev = items[(idx - 1 + items.length) % items.length];
      prev?.focus();
    } else if (e.key === 'Escape') {
      e.preventDefault();
      setOpenDesktopDropdown(null);
      triggerRefs.current[groupId]?.focus();
    }
  };

  const waUrl = buildWhatsAppUrl(site.whatsapp, site.greeting);

  return (
    <header className="site-header" ref={navRef}>
      {/* Top slim black info bar */}
      <div className="header-topbar">
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
          <Icon name="mapPin" size={13} />
          <span>Academy Rd, Lang'ata (MQ73+368) • Mon–Sat 8:00 AM – 6:00 PM</span>
        </span>
        <a
          href={`tel:${site.phone.replace(/\s+/g, '')}`}
          style={{ color: 'var(--red)', fontWeight: 700, display: 'inline-flex', alignItems: 'center', gap: '5px' }}
        >
          <Icon name="phone" size={13} />
          <span>{site.phone}</span>
        </a>
      </div>

      {/* Main Nav Bar */}
      <div className="header-main">
        <Link to="/" className="brand-link" aria-label={site.name}>
          <div className="brand-logo-box">
            <img src={smkLogo} alt={site.name} className="brand-logo-img" />
          </div>
        </Link>

        {/* Desktop Links: Home, Who We Are (dropdown), Shop & Services (dropdown), Contact & Booking */}
        <nav className="desktop-nav" aria-label="Primary navigation">
          <Link
            to="/"
            className={`nav-link ${isRouteActive('/') ? 'is-active' : ''}`}
            aria-current={isRouteActive('/') ? 'page' : undefined}
          >
            Home
          </Link>

          {DROPDOWN_GROUPS.map(group => {
            const isOpen = openDesktopDropdown === group.id;
            const hasActiveChild = group.items.some(item => isRouteActive(item.path));

            return (
              <div
                key={group.id}
                className="nav-dropdown"
                onMouseEnter={() => setOpenDesktopDropdown(group.id)}
                onMouseLeave={() => setOpenDesktopDropdown(null)}
                onKeyDown={e => handleDropdownKeyDown(group.id, e)}
              >
                <button
                  ref={el => { triggerRefs.current[group.id] = el; }}
                  type="button"
                  className={`nav-dropdown-trigger ${hasActiveChild ? 'is-active' : ''} ${isOpen ? 'is-open' : ''}`}
                  aria-expanded={isOpen}
                  aria-haspopup="menu"
                  onClick={() => setOpenDesktopDropdown(prev => (prev === group.id ? null : group.id))}
                >
                  <span>{group.label}</span>
                  <Icon name="chevronDown" size={15} className="nav-dropdown-chevron" />
                </button>

                <div
                  ref={el => { menuRefs.current[group.id] = el; }}
                  className={`nav-dropdown-menu ${isOpen ? 'is-open' : ''}`}
                  role="menu"
                  aria-hidden={!isOpen}
                >
                  <div className="nav-dropdown-panel">
                    {group.items.map(item => {
                      const active = isRouteActive(item.path);
                      return (
                        <Link
                          key={item.path}
                          to={item.path}
                          role="menuitem"
                          tabIndex={isOpen ? 0 : -1}
                          className={`dropdown-item ${active ? 'is-active' : ''}`}
                          onClick={() => setOpenDesktopDropdown(null)}
                        >
                          <Icon name={item.icon} size={16} />
                          <span>{item.label}</span>
                        </Link>
                      );
                    })}
                  </div>
                </div>
              </div>
            );
          })}

          <Link
            to="/contact"
            className={`nav-link ${isRouteActive('/contact') ? 'is-active' : ''}`}
            aria-current={isRouteActive('/contact') ? 'page' : undefined}
          >
            Contact &amp; Booking
          </Link>
        </nav>

        {/* Action buttons */}
        <div className="header-actions">
          <a
            href={waUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="btn btn-whatsapp btn-sm header-wa-btn"
            aria-label="Chat on WhatsApp"
          >
            <WhatsAppVectorIcon tint="var(--white)" size={16} />
            <span className="header-wa-label">WhatsApp</span>
          </a>

          <Link
            to="/admin"
            className={`btn btn-sm header-admin-pill ${isAdminAuthenticated ? 'btn-primary' : 'btn-secondary'}`}
            title="Admin Studio"
          >
            <Icon name="lock" size={14} />
            <span>{isAdminAuthenticated ? 'Admin Active' : 'Admin'}</span>
          </Link>

          <button
            type="button"
            onClick={() => setMobileMenuOpen(prev => !prev)}
            className="btn btn-secondary btn-icon mobile-menu-btn"
            aria-label={mobileMenuOpen ? 'Close navigation menu' : 'Open navigation menu'}
            aria-expanded={mobileMenuOpen}
          >
            <Icon name={mobileMenuOpen ? 'close' : 'menu'} size={20} />
          </button>
        </div>
      </div>

      {/* Mobile Drawer */}
      {mobileMenuOpen && (
        <nav className="mobile-drawer" aria-label="Mobile menu">
          <Link
            to="/"
            onClick={() => setMobileMenuOpen(false)}
            className={`mobile-drawer-link ${isRouteActive('/') ? 'is-active' : ''}`}
          >
            <Icon name="home" size={18} />
            <span>Home</span>
          </Link>

          {DROPDOWN_GROUPS.map(group => {
            const isExpanded = Boolean(openMobileGroups[group.id]);
            const hasActiveChild = group.items.some(item => isRouteActive(item.path));

            return (
              <div key={group.id} className="mobile-drawer-group">
                <button
                  type="button"
                  className={`mobile-drawer-trigger ${hasActiveChild ? 'is-active' : ''}`}
                  aria-expanded={isExpanded}
                  onClick={() => toggleMobileGroup(group.id)}
                >
                  <span>{group.label}</span>
                  <Icon
                    name="chevronDown"
                    size={16}
                    style={{
                      transform: isExpanded ? 'rotate(180deg)' : 'rotate(0deg)',
                      transition: 'transform .35s var(--spring-bouncy)'
                    }}
                  />
                </button>
                {isExpanded && (
                  <div className="mobile-drawer-sublinks">
                    {group.items.map(item => {
                      const active = isRouteActive(item.path);
                      return (
                        <Link
                          key={item.path}
                          to={item.path}
                          onClick={() => setMobileMenuOpen(false)}
                          className={`mobile-drawer-sublink ${active ? 'is-active' : ''}`}
                        >
                          <Icon name={item.icon} size={16} />
                          <span>{item.label}</span>
                        </Link>
                      );
                    })}
                  </div>
                )}
              </div>
            );
          })}

          <Link
            to="/contact"
            onClick={() => setMobileMenuOpen(false)}
            className={`mobile-drawer-link ${isRouteActive('/contact') ? 'is-active' : ''}`}
          >
            <Icon name="calendar" size={18} />
            <span>Contact &amp; Booking</span>
          </Link>

          <Link
            to="/admin"
            onClick={() => setMobileMenuOpen(false)}
            className="mobile-drawer-link is-active"
          >
            <Icon name="lock" size={18} />
            <span>Admin Studio</span>
            <Icon name="arrowRight" size={16} style={{ marginLeft: 'auto' }} />
          </Link>
        </nav>
      )}
    </header>
  );
}
