import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { formatArticleDate } from '../utils/blogHelpers';
import { Icon } from './Icon';
import { ShareMenu } from './ShareMenu';

export function BlogCard({ article }) {
  const [shareOpen, setShareOpen] = useState(false);
  const articlePath = `/blog/${article.slug}`;
  const displayDate = formatArticleDate(article.publishedAt || article.createdAt);

  return (
    <article className="card" style={{ display: 'flex', flexDirection: 'column' }}>
      <Link to={articlePath} className="card-media blog-card-media" aria-label={article.title}>
        <img
          src={article.featuredImage}
          alt={article.title}
          loading="lazy"
        />
      </Link>

      <div
        style={{
          padding: '18px',
          display: 'flex',
          flexDirection: 'column',
          flex: 1,
          justifyContent: 'space-between',
          gap: '14px'
        }}
      >
        <div>
          <div className="blog-card-meta" style={{ marginBottom: '8px' }}>
            <span className="blog-card-meta-item">
              <Icon name="user" size={13} style={{ color: 'var(--red)' }} />
              <span>{article.author}</span>
            </span>
            <span className="blog-card-meta-item">
              <Icon name="calendar" size={13} style={{ color: 'var(--red)' }} />
              <span>{displayDate}</span>
            </span>
          </div>

          <h3 style={{ fontSize: 'var(--font-lg)', margin: '0 0 8px', color: 'var(--black)' }}>
            <Link to={articlePath} style={{ color: 'inherit' }}>
              {article.title}
            </Link>
          </h3>

          <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>
            {article.briefDescription}
          </p>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
            <Link to={articlePath} className="btn btn-primary btn-sm" style={{ flex: 1 }}>
              <span>Read More</span>
              <Icon name="arrowRight" size={15} />
            </Link>
            <button
              type="button"
              onClick={() => setShareOpen(prev => !prev)}
              className="btn btn-outline btn-sm"
              aria-expanded={shareOpen}
              aria-label={`Share ${article.title}`}
            >
              <Icon name="share" size={15} />
              <span>Share</span>
            </button>
          </div>

          {shareOpen && <ShareMenu article={article} compact />}
        </div>
      </div>
    </article>
  );
}
