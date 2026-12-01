import { useEffect } from 'react';

const CLICK_FEEDBACK_SELECTOR =
  '.btn, .chip, .tab, .card, .pg button, .acc-trigger, .badge, .al, .pal div, .dropdown-item, .nav-link';

/**
 * Global click feedback listener and IntersectionObserver coordinator for
 * scroll reveals, staggered children, accent lines, and stat counter pops.
 */
export function useSpringSystem(routeKey) {
  useEffect(() => {
    const handlePointerClick = e => {
      const target = e.target?.closest?.(CLICK_FEEDBACK_SELECTOR);
      if (!target || target.disabled) return;
      const prevTransform = target.style.transform;
      target.style.transform = 'scale(0.96)';
      setTimeout(() => {
        if (target.style.transform === 'scale(0.96)') {
          target.style.transform = prevTransform;
        }
      }, 120);
    };

    document.addEventListener('click', handlePointerClick);
    return () => document.removeEventListener('click', handlePointerClick);
  }, []);

  useEffect(() => {
    const revealEls = Array.from(
      document.querySelectorAll('.scroll-reveal, .stagger-children, .section-accent-line')
    );
    const statEls = Array.from(document.querySelectorAll('.stat-value'));

    if (typeof IntersectionObserver === 'undefined') {
      revealEls.forEach(el => el.classList.add('is-visible'));
      return;
    }

    const revealObserver = new IntersectionObserver(
      entries => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            revealObserver.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.08, rootMargin: '0px 0px -20px 0px' }
    );

    revealEls.forEach(el => {
      const rect = el.getBoundingClientRect();
      if (rect.top < window.innerHeight * 0.95) {
        el.classList.add('is-visible');
      } else {
        revealObserver.observe(el);
      }
    });

    const statObserver = new IntersectionObserver(
      entries => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            const el = entry.target;
            el.classList.add('is-popped');
            setTimeout(() => {
              el.classList.remove('is-popped');
            }, 350);
            statObserver.unobserve(el);
          }
        });
      },
      { threshold: 0.5 }
    );

    statEls.forEach(el => statObserver.observe(el));

    return () => {
      revealObserver.disconnect();
      statObserver.disconnect();
    };
  }, [routeKey]);
}

/**
 * Traps Tab focus inside an active modal dialog and closes it on Escape.
 */
export function useModalFocusTrap(isOpen, onClose, containerRef) {
  useEffect(() => {
    if (!isOpen || !containerRef.current) return;
    const container = containerRef.current;
    const previousFocused = document.activeElement;

    const getFocusable = () =>
      Array.from(
        container.querySelectorAll(
          'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'
        )
      ).filter(el => el.offsetParent !== null);

    const focusables = getFocusable();
    if (focusables.length > 0) {
      focusables[0].focus();
    }

    const handleKeyDown = e => {
      if (e.key === 'Escape') {
        e.stopPropagation();
        onClose();
        return;
      }
      if (e.key !== 'Tab') return;
      const items = getFocusable();
      if (items.length === 0) return;
      const first = items[0];
      const last = items[items.length - 1];
      if (e.shiftKey && document.activeElement === first) {
        e.preventDefault();
        last.focus();
      } else if (!e.shiftKey && document.activeElement === last) {
        e.preventDefault();
        first.focus();
      }
    };

    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('keydown', handleKeyDown);
      if (previousFocused && typeof previousFocused.focus === 'function') {
        previousFocused.focus();
      }
    };
  }, [isOpen, onClose, containerRef]);
}
