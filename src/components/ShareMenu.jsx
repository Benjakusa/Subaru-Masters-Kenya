import React, { useState } from 'react';
import { useSite } from '../context/SiteContext';
import { buildArticleUrl } from '../utils/blogHelpers';
import { WhatsAppVectorIcon } from './Navbar';
import { Icon } from './Icon';

export function ShareMenu({ article, compact = false }) {
  const { showToast } = useSite();
  const [copied, setCopied] = useState(false);

  const articleUrl = buildArticleUrl(article.slug);
  const shareText = `${article.title} — ${article.briefDescription}`;
  const whatsappUrl = `https://wa.me/?text=${encodeURIComponent(`${article.title}\n${articleUrl}`)}`;
  const facebookUrl = `https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(articleUrl)}`;
  const xUrl = `https://twitter.com/intent/tweet?text=${encodeURIComponent(article.title)}&url=${encodeURIComponent(articleUrl)}`;
  const canNativeShare = typeof navigator !== 'undefined' && typeof navigator.share === 'function';

  const handleCopy = async () => {
    let copiedOk = false;
    if (window.isSecureContext && navigator.clipboard && navigator.clipboard.writeText) {
      try {
        await navigator.clipboard.writeText(articleUrl);
        copiedOk = true;
      } catch {
        copiedOk = false;
      }
    }
    if (!copiedOk) {
      try {
        const el = document.createElement('textarea');
        el.value = articleUrl;
        el.setAttribute('readonly', '');
        el.style.position = 'fixed';
        el.style.opacity = '0';
        el.style.left = '-9999px';
        document.body.appendChild(el);
        el.focus();
        el.select();
        copiedOk = document.execCommand('copy');
        document.body.removeChild(el);
      } catch {
        copiedOk = false;
      }
    }
    if (copiedOk) {
      setCopied(true);
      showToast('Article link copied to clipboard');
      setTimeout(() => setCopied(false), 2200);
    } else {
      showToast('Could not copy link');
    }
  };

  const handleNativeShare = async () => {
    try {
      await navigator.share({
        title: article.title,
        text: shareText,
        url: articleUrl
      });
    } catch {
      // Ignore user cancellation
    }
  };

  return (
    <div className="blog-share-tray" aria-label={`Share ${article.title}`}>
      <a
        href={whatsappUrl}
        target="_blank"
        rel="noopener noreferrer"
        className="btn btn-whatsapp btn-sm"
        aria-label="Share on WhatsApp"
      >
        <WhatsAppVectorIcon tint="var(--white)" size={15} />
        {!compact && <span>WhatsApp</span>}
      </a>

      <a
        href={facebookUrl}
        target="_blank"
        rel="noopener noreferrer"
        className="btn btn-secondary btn-sm"
        aria-label="Share on Facebook"
      >
        <Icon name="facebook" size={15} />
        {!compact && <span>Facebook</span>}
      </a>

      <a
        href={xUrl}
        target="_blank"
        rel="noopener noreferrer"
        className="btn btn-outline btn-sm"
        aria-label="Share on X"
      >
        <Icon name="xSocial" size={15} />
        {!compact && <span>X</span>}
      </a>

      <button
        type="button"
        onClick={handleCopy}
        className="btn btn-outline btn-sm"
        aria-label="Copy article link"
      >
        <Icon name={copied ? 'check' : 'copy'} size={15} />
        <span>{copied ? 'Copied' : 'Copy Link'}</span>
      </button>

      {canNativeShare && (
        <button
          type="button"
          onClick={handleNativeShare}
          className="btn btn-primary btn-sm"
          aria-label="Share via device"
        >
          <Icon name="share" size={15} />
          <span>Share</span>
        </button>
      )}
    </div>
  );
}
