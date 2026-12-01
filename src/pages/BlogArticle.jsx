import React, { useEffect, useMemo } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { buildArticleUrl, formatArticleDate, sanitizeArticleHtml } from '../utils/blogHelpers';
import { Icon } from '../components/Icon';
import { ShareMenu } from '../components/ShareMenu';

function setMetaTag(attrName, attrValue, content) {
  let el = document.head.querySelector(`meta[${attrName}="${attrValue}"]`);
  if (!el) {
    el = document.createElement('meta');
    el.setAttribute(attrName, attrValue);
    document.head.appendChild(el);
  }
  el.setAttribute('content', content);
}

export function BlogArticle() {
  const { slug } = useParams();
  const { publishedBlogs, siteData } = useSite();

  const article = useMemo(
    () => publishedBlogs.find(b => b.slug === slug),
    [publishedBlogs, slug]
  );

  useEffect(() => {
    window.scrollTo(0, 0);
  }, [slug]);

  useEffect(() => {
    const defaultTitle = siteData.site.seoTitle || 'Subaru Master Mechanics Kenya | Lang\'ata & Karen Subaru Garage';
    const defaultDesc = siteData.site.seoDescription || '';
    if (!article) {
      document.title = `Article Not Found | ${siteData.site.name}`;
      return () => {
        document.title = defaultTitle;
      };
    }

    const articleUrl = buildArticleUrl(article.slug);
    document.title = `${article.title} | ${siteData.site.name}`;
    setMetaTag('name', 'description', article.briefDescription);
    setMetaTag('property', 'og:type', 'article');
    setMetaTag('property', 'og:title', article.title);
    setMetaTag('property', 'og:description', article.briefDescription);
    setMetaTag('property', 'og:image', article.featuredImage);
    setMetaTag('property', 'og:url', articleUrl);
    setMetaTag('name', 'twitter:card', 'summary_large_image');
    setMetaTag('name', 'twitter:title', article.title);
    setMetaTag('name', 'twitter:description', article.briefDescription);
    setMetaTag('name', 'twitter:image', article.featuredImage);

    let canonical = document.head.querySelector('link[rel="canonical"]');
    if (!canonical) {
      canonical = document.createElement('link');
      canonical.setAttribute('rel', 'canonical');
      document.head.appendChild(canonical);
    }
    canonical.setAttribute('href', articleUrl);

    let ldJson = document.head.querySelector('script[data-article-ld="true"]');
    if (!ldJson) {
      ldJson = document.createElement('script');
      ldJson.setAttribute('type', 'application/ld+json');
      ldJson.setAttribute('data-article-ld', 'true');
      document.head.appendChild(ldJson);
    }
    ldJson.textContent = JSON.stringify({
      '@context': 'https://schema.org',
      '@type': 'Article',
      headline: article.title,
      description: article.briefDescription,
      image: [article.featuredImage],
      author: {
        '@type': 'Person',
        name: article.author
      },
      publisher: {
        '@type': 'Organization',
        name: siteData.site.name
      },
      datePublished: article.publishedAt || article.createdAt,
      dateModified: article.updatedAt || article.publishedAt || article.createdAt,
      mainEntityOfPage: articleUrl
    });

    return () => {
      document.title = defaultTitle;
      setMetaTag('name', 'description', defaultDesc);
    };
  }, [article, siteData.site]);

  if (!article) {
    return (
      <div className="container section" style={{ textAlign: 'center', maxWidth: '640px' }}>
        <span className="eyebrow">Blog</span>
        <h1 style={{ marginBottom: '12px' }}>Article Not Found</h1>
        <p style={{ color: 'var(--black-70)', marginBottom: '24px' }}>
          This article may have been moved or unpublished. Explore our latest maintenance tips and garage insights below.
        </p>
        <Link to="/reviews#blog-section" className="btn btn-primary">
          <Icon name="arrowLeft" size={16} />
          <span>Back to Latest Articles</span>
        </Link>
      </div>
    );
  }

  const cleanHtml = sanitizeArticleHtml(article.content);
  const displayDate = formatArticleDate(article.publishedAt || article.createdAt);

  return (
    <article className="container section">
      <div className="article-container">
        <div style={{ marginBottom: '20px' }}>
          <Link to="/reviews#blog-section" className="btn btn-outline btn-sm">
            <Icon name="arrowLeft" size={15} />
            <span>Back to Blog</span>
          </Link>
        </div>

        <span className="eyebrow">Insights &amp; Automotive Tips</span>
        <h1 className="hero-headline" style={{ marginBottom: '12px' }}>
          {article.title}
        </h1>

        <div className="blog-card-meta" style={{ marginBottom: '18px' }}>
          <span className="blog-card-meta-item">
            <Icon name="user" size={15} style={{ color: 'var(--red)' }} />
            <span>{article.author}</span>
          </span>
          <span className="blog-card-meta-item">
            <Icon name="calendar" size={15} style={{ color: 'var(--red)' }} />
            <span>{displayDate}</span>
          </span>
        </div>

        <p style={{ fontSize: 'var(--font-md)', color: 'var(--black-70)', marginBottom: '22px', fontWeight: 500 }}>
          {article.briefDescription}
        </p>

        <div className="article-hero-img">
          <img src={article.featuredImage} alt={article.title} />
        </div>

        <div
          className="article-body"
          dangerouslySetInnerHTML={{ __html: cleanHtml }}
        />

        <div
          className="card-padded"
          style={{ marginTop: '36px', background: 'var(--black-05)', boxShadow: 'var(--sh-sm)' }}
        >
          <h3 style={{ fontSize: 'var(--font-lg)', marginBottom: '10px' }}>Share This Article</h3>
          <ShareMenu article={article} />
        </div>

        <div style={{ marginTop: '28px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
          <Link to="/reviews#blog-section" className="btn btn-outline btn-sm">
            <Icon name="arrowLeft" size={15} />
            <span>Back to Latest Articles</span>
          </Link>
          <Link to="/contact" className="btn btn-primary btn-sm">
            <span>Book Subaru Inspection</span>
            <Icon name="arrowRight" size={15} />
          </Link>
        </div>
      </div>
    </article>
  );
}
