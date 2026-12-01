import React, { useMemo, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { formatKes, buildProductWhatsAppMessage, buildWhatsAppUrl } from '../utils/helpers';
import { SUBARU_MODELS } from '../data/seedData';
import { WhatsAppVectorIcon } from '../components/Navbar';
import { FloatingInput } from '../components/FloatingInput';
import { Icon } from '../components/Icon';
import { useModalFocusTrap } from '../utils/springSystem';

const ITEMS_PER_PAGE = 6;

export function Parts() {
  const { siteData } = useSite();
  const [searchParams, setSearchParams] = useSearchParams();
  const productIdParam = searchParams.get('product');
  const modalRef = useRef(null);

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [selectedModel, setSelectedModel] = useState('All');
  const [inStockOnly, setInStockOnly] = useState(false);
  const [sortBy, setSortBy] = useState('newest');
  const [page, setPage] = useState(1);

  const categories = [{ id: 'All', name: 'All Categories' }, ...siteData.categories];
  const products = siteData.products.filter(p => p.published);

  const filteredProducts = useMemo(() => {
    return products
      .filter(p => {
        const matchesSearch =
          p.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
          p.partNumber.toLowerCase().includes(searchQuery.toLowerCase()) ||
          p.summary.toLowerCase().includes(searchQuery.toLowerCase());
        const matchesCat = selectedCategory === 'All' || p.categoryId === selectedCategory;
        const matchesModel =
          selectedModel === 'All' ||
          p.models.some(m => m.toLowerCase().includes(selectedModel.toLowerCase()));
        const matchesStock = !inStockOnly || p.stock;
        return matchesSearch && matchesCat && matchesModel && matchesStock;
      })
      .sort((a, b) => {
        if (sortBy === 'price_asc') return (a.price || 0) - (b.price || 0);
        if (sortBy === 'price_desc') return (b.price || 0) - (a.price || 0);
        if (sortBy === 'name') return a.name.localeCompare(b.name);
        return (b.created || 0) - (a.created || 0);
      });
  }, [products, searchQuery, selectedCategory, selectedModel, inStockOnly, sortBy]);

  const totalPages = Math.max(1, Math.ceil(filteredProducts.length / ITEMS_PER_PAGE));
  const currentPage = Math.min(page, totalPages);
  const paginatedProducts = filteredProducts.slice(
    (currentPage - 1) * ITEMS_PER_PAGE,
    currentPage * ITEMS_PER_PAGE
  );

  const activeModalProduct = products.find(p => p.id === productIdParam);

  const closeModal = () => {
    searchParams.delete('product');
    setSearchParams(searchParams);
  };

  useModalFocusTrap(Boolean(activeModalProduct), closeModal, modalRef);

  return (
    <div>
      {/* Banner */}
      <section className="page-banner">
        <div className="page-banner-inner">
          <span className="eyebrow">Parts Desk</span>
          <h1 className="hero-headline" style={{ marginBottom: '14px', color: 'var(--white)' }}>Genuine Parts &amp; Ex-Japan Drivetrains</h1>
          <p className="hero-subtext" style={{ color: 'var(--white-75)', fontSize: 'var(--font-md)', marginBottom: 0 }}>
            Supplied in Nairobi and delivered reliably across Kenya and East Africa.
          </p>
        </div>
      </section>

      <div className="container section">
        {/* Filters & Search Toolbar */}
        <div
          className="card-padded scroll-reveal"
          style={{
            marginBottom: 'clamp(24px, 4vw, 40px)',
            display: 'flex',
            flexDirection: 'column',
            gap: '18px'
          }}
        >
          <div className="grid-auto-sm">
            <FloatingInput
              label="Search Spare Parts"
              placeholder="Name, part no, or keyword..."
              value={searchQuery}
              onChange={e => {
                setSearchQuery(e.target.value);
                setPage(1);
              }}
            />

            <FloatingInput
              label="Category"
              asSelect
              value={selectedCategory}
              onChange={e => {
                setSelectedCategory(e.target.value);
                setPage(1);
              }}
            >
              {categories.map(c => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </FloatingInput>

            <FloatingInput
              label="Subaru Model"
              asSelect
              value={selectedModel}
              onChange={e => {
                setSelectedModel(e.target.value);
                setPage(1);
              }}
            >
              <option value="All">All Subaru Models</option>
              {SUBARU_MODELS.map((m, i) => (
                <option key={i} value={m}>{m}</option>
              ))}
            </FloatingInput>

            <FloatingInput
              label="Sort By"
              asSelect
              value={sortBy}
              onChange={e => {
                setSortBy(e.target.value);
                setPage(1);
              }}
            >
              <option value="newest">Sort: Newest First</option>
              <option value="price_asc">Price: Low to High</option>
              <option value="price_desc">Price: High to Low</option>
              <option value="name">Name: A to Z</option>
            </FloatingInput>
          </div>

          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              flexWrap: 'wrap',
              gap: '12px',
              paddingTop: '12px',
              borderTop: '1px solid var(--black-15)'
            }}
          >
            <label
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '10px',
                fontSize: 'var(--font-sm)',
                fontWeight: 500,
                cursor: 'pointer'
              }}
            >
              <input
                type="checkbox"
                className="spring-checkbox"
                checked={inStockOnly}
                onChange={e => {
                  setInStockOnly(e.target.checked);
                  setPage(1);
                }}
              />
              <span>In-stock items only</span>
            </label>
            <span style={{ fontSize: 'var(--font-sm)', color: 'var(--black-70)', fontWeight: 600 }}>
              Showing {filteredProducts.length} spare parts
            </span>
          </div>
        </div>

        {/* Products Grid */}
        {filteredProducts.length === 0 ? (
          <div style={{ textAlign: 'center', padding: 'clamp(36px, 6vw, 72px) 20px', background: 'var(--black-05)', borderRadius: 'var(--radius-md)' }}>
            <h3 style={{ marginBottom: '10px' }}>No spare parts found</h3>
            <p style={{ color: 'var(--black-70)', marginBottom: 0 }}>Try broadening your search or resetting filters.</p>
          </div>
        ) : (
          <>
            <div className="grid-auto-md stagger-children">
              {paginatedProducts.map(product => {
                const catName = siteData.categories.find(c => c.id === product.categoryId)?.name || 'Parts';
                const waMsg = buildProductWhatsAppMessage(product, catName);
                const waOrderUrl = buildWhatsAppUrl(siteData.site.whatsapp, waMsg);

                return (
                  <article key={product.id} className="card" style={{ display: 'flex', flexDirection: 'column' }}>
                    <div className="card-media" style={{ height: '210px' }}>
                      <img
                        src={product.images[0] || 'https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=600&q=80'}
                        alt={product.name}
                        style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
                      />
                      <span
                        className={`badge ${product.stock ? '' : 'badge-attention'}`}
                        style={{
                          position: 'absolute',
                          top: '10px',
                          right: '10px',
                          background: product.stock ? 'var(--red)' : 'var(--black)',
                          color: 'var(--white)',
                          fontSize: '0.7rem'
                        }}
                      >
                        {product.stock ? 'IN STOCK' : 'FEW LEFT'}
                      </span>
                    </div>
                    <div style={{ padding: '18px', display: 'flex', flexDirection: 'column', flex: 1, justifyContent: 'space-between', gap: '14px' }}>
                      <div>
                        <div style={{ display: 'flex', justifyContent: 'space-between', gap: '8px', flexWrap: 'wrap', fontSize: 'var(--font-xs)', color: 'var(--red)', fontWeight: 700, marginBottom: '6px' }}>
                          <span>{catName}</span>
                          {product.partNumber && <span style={{ color: 'var(--black-50)' }}>#{product.partNumber}</span>}
                        </div>
                        <h3 style={{ fontSize: 'var(--font-lg)', margin: '0 0 8px', color: 'var(--black)' }}>{product.name}</h3>
                        <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>{product.summary}</p>
                      </div>
                      <div>
                        <div style={{ fontSize: 'var(--font-lg)', color: 'var(--black)', fontWeight: 700, marginBottom: '12px' }}>
                          {formatKes(product.price)}
                        </div>
                        <div style={{ display: 'flex', gap: '10px' }}>
                          <button
                            type="button"
                            onClick={() => {
                              searchParams.set('product', product.id);
                              setSearchParams(searchParams);
                            }}
                            className="btn btn-secondary btn-sm"
                            style={{ flex: 1 }}
                          >
                            Details
                          </button>
                          <a
                            href={waOrderUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="btn btn-whatsapp btn-sm btn-icon"
                            title="Order via WhatsApp"
                            aria-label={`Order ${product.name} via WhatsApp`}
                          >
                            <WhatsAppVectorIcon tint="var(--white)" size={16} />
                          </a>
                        </div>
                      </div>
                    </div>
                  </article>
                );
              })}
            </div>

            {totalPages > 1 && (
              <nav className="pg" aria-label="Parts pagination">
                <button
                  type="button"
                  disabled={currentPage <= 1}
                  onClick={() => setPage(p => Math.max(1, p - 1))}
                  aria-label="Previous page"
                >
                  <Icon name="chevronLeft" size={16} />
                </button>
                {Array.from({ length: totalPages }).map((_, idx) => {
                  const pNum = idx + 1;
                  return (
                    <button
                      key={pNum}
                      type="button"
                      onClick={() => setPage(pNum)}
                      className={currentPage === pNum ? 'is-active' : ''}
                      aria-current={currentPage === pNum ? 'page' : undefined}
                    >
                      {pNum}
                    </button>
                  );
                })}
                <button
                  type="button"
                  disabled={currentPage >= totalPages}
                  onClick={() => setPage(p => Math.min(totalPages, p + 1))}
                  aria-label="Next page"
                >
                  <Icon name="chevronRight" size={16} />
                </button>
              </nav>
            )}
          </>
        )}
      </div>

      {/* Product Detail Modal */}
      {activeModalProduct && (
        <div className="modal-backdrop" onClick={closeModal}>
          <div
            ref={modalRef}
            className="modal-panel"
            onClick={e => e.stopPropagation()}
            role="dialog"
            aria-modal="true"
            aria-label={activeModalProduct.name}
          >
            <div style={{ height: 'clamp(200px, 35vw, 300px)', background: 'var(--black-05)', position: 'relative' }}>
              <img
                src={activeModalProduct.images[0]}
                alt={activeModalProduct.name}
                style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
              />
              <button
                type="button"
                onClick={closeModal}
                className="btn btn-primary btn-icon modal-close-btn"
                aria-label="Close modal"
                style={{ position: 'absolute', top: '14px', right: '14px' }}
              >
                <Icon name="close" size={18} />
              </button>
            </div>
            <div style={{ padding: 'clamp(18px, 4vw, 30px)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '8px', marginBottom: '8px' }}>
                <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', fontWeight: 700, textTransform: 'uppercase' }}>
                  {siteData.categories.find(c => c.id === activeModalProduct.categoryId)?.name}
                </span>
                {activeModalProduct.partNumber && (
                  <span style={{ fontSize: 'var(--font-xs)', color: 'var(--black-50)' }}>Part No: #{activeModalProduct.partNumber}</span>
                )}
              </div>
              <h2 style={{ marginBottom: '10px' }}>{activeModalProduct.name}</h2>
              <div style={{ fontSize: 'var(--font-h3)', color: 'var(--black)', fontWeight: 700, marginBottom: '16px' }}>
                {formatKes(activeModalProduct.price)}
              </div>
              <p style={{ color: 'var(--black-70)', marginBottom: '20px' }}>
                {activeModalProduct.description || activeModalProduct.summary}
              </p>
              {activeModalProduct.models?.length > 0 && (
                <div style={{ marginBottom: '22px' }}>
                  <h4 style={{ fontSize: 'var(--font-sm)', marginBottom: '8px' }}>Compatible Models:</h4>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                    {activeModalProduct.models.map((m, i) => (
                      <span
                        key={i}
                        className="chip"
                        style={{ background: 'var(--black-05)', border: 'none' }}
                      >
                        {m}
                      </span>
                    ))}
                  </div>
                </div>
              )}
              <a
                href={buildWhatsAppUrl(siteData.site.whatsapp, buildProductWhatsAppMessage(activeModalProduct, 'Parts Desk'))}
                target="_blank"
                rel="noopener noreferrer"
                className="btn btn-whatsapp btn-block"
              >
                <WhatsAppVectorIcon tint="var(--white)" size={18} />
                <span>Order via WhatsApp Chat</span>
              </a>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
