import React, { useState, useMemo } from 'react';
import { useSearchParams } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { formatKes, buildProductWhatsAppMessage, buildWhatsAppUrl } from '../utils/helpers';
import { SUBARU_MODELS } from '../data/seedData';
import { WhatsAppVectorIcon } from '../components/Navbar';

export function Parts() {
  const { siteData, site } = useSite();
  const [searchParams, setSearchParams] = useSearchParams();
  const productIdParam = searchParams.get('product');

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [selectedModel, setSelectedModel] = useState('All');
  const [inStockOnly, setInStockOnly] = useState(false);
  const [sortBy, setSortBy] = useState('newest');

  const categories = [{ id: 'All', name: 'All Categories' }, ...siteData.categories];
  const products = siteData.products.filter(p => p.published);

  const filteredProducts = useMemo(() => {
    return products.filter(p => {
      const matchesSearch = p.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
        p.partNumber.toLowerCase().includes(searchQuery.toLowerCase()) ||
        p.summary.toLowerCase().includes(searchQuery.toLowerCase());
      const matchesCat = selectedCategory === 'All' || p.categoryId === selectedCategory;
      const matchesModel = selectedModel === 'All' || p.models.some(m => m.toLowerCase().includes(selectedModel.toLowerCase()));
      const matchesStock = !inStockOnly || p.stock;
      return matchesSearch && matchesCat && matchesModel && matchesStock;
    }).sort((a, b) => {
      if (sortBy === 'price_asc') return (a.price || 0) - (b.price || 0);
      if (sortBy === 'price_desc') return (b.price || 0) - (a.price || 0);
      if (sortBy === 'name') return a.name.localeCompare(b.name);
      return (b.created || 0) - (a.created || 0); // newest
    });
  }, [products, searchQuery, selectedCategory, selectedModel, inStockOnly, sortBy]);

  const activeModalProduct = products.find(p => p.id === productIdParam);

  const closeModal = () => {
    searchParams.delete('product');
    setSearchParams(searchParams);
  };

  return (
    <div>
      {/* Banner */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '60px 20px', textAlign: 'center' }}>
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '14px', letterSpacing: '1px' }}>PARTS DESK</span>
          <h1 style={{ fontSize: '42px', marginTop: '10px', marginBottom: '16px' }}>Genuine Parts & Ex-Japan Drivetrains</h1>
          <p style={{ color: 'var(--white-75)', fontSize: '16px' }}>Supplied in Nairobi and delivered reliably across Kenya and East Africa.</p>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '0 auto', padding: '60px 20px' }}>
        {/* Filters & Search Toolbar */}
        <div style={{ background: 'var(--white)', padding: '24px', borderRadius: '8px', boxShadow: 'var(--sh-md)', marginBottom: '40px', display: 'flex', flexDirection: 'column', gap: '20px' }}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))', gap: '16px' }}>
            <input
              type="text"
              placeholder="Search parts by name, number or keyword..."
              value={searchQuery}
              onChange={e => setSearchQuery(e.target.value)}
              style={{
                background: 'var(--black-05)',
                padding: '12px 16px',
                borderRadius: '4px',
                fontSize: '14px',
                color: 'var(--black)'
              }}
            />

            <select
              value={selectedCategory}
              onChange={e => setSelectedCategory(e.target.value)}
              style={{
                background: 'var(--black-05)',
                padding: '12px 16px',
                borderRadius: '4px',
                fontSize: '14px',
                color: 'var(--black)'
              }}
            >
              {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>

            <select
              value={selectedModel}
              onChange={e => setSelectedModel(e.target.value)}
              style={{
                background: 'var(--black-05)',
                padding: '12px 16px',
                borderRadius: '4px',
                fontSize: '14px',
                color: 'var(--black)'
              }}
            >
              <option value="All">All Subaru Models</option>
              {SUBARU_MODELS.map((m, i) => <option key={i} value={m}>{m}</option>)}
            </select>

            <select
              value={sortBy}
              onChange={e => setSortBy(e.target.value)}
              style={{
                background: 'var(--black-05)',
                padding: '12px 16px',
                borderRadius: '4px',
                fontSize: '14px',
                color: 'var(--black)'
              }}
            >
              <option value="newest">Sort: Newest First</option>
              <option value="price_asc">Price: Low to High</option>
              <option value="price_desc">Price: High to Low</option>
              <option value="name">Name: A to Z</option>
            </select>
          </div>

          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingTop: '10px', borderTop: '1px solid var(--black-15)' }}>
            <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '14px', fontWeight: 500, cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={inStockOnly}
                onChange={e => setInStockOnly(e.target.checked)}
                style={{ width: '16px', height: '16px', accentColor: 'var(--red)' }}
              />
              In-stock items only
            </label>
            <span style={{ fontSize: '14px', color: 'var(--black-70)', fontFamily: 'var(--font-heading)' }}>
              Showing {filteredProducts.length} spare parts
            </span>
          </div>
        </div>

        {/* Products Grid */}
        {filteredProducts.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '80px 20px', background: 'var(--black-05)', borderRadius: '8px' }}>
            <h3 style={{ fontSize: '22px', marginBottom: '10px' }}>No spare parts found</h3>
            <p style={{ color: 'var(--black-70)', fontSize: '15px' }}>Try broadening your search or resetting filters.</p>
          </div>
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '24px' }}>
            {filteredProducts.map(product => {
              const catName = siteData.categories.find(c => c.id === product.categoryId)?.name || "Parts";
              const waMsg = buildProductWhatsAppMessage(product, catName);
              const waOrderUrl = buildWhatsAppUrl(siteData.site.whatsapp, waMsg);

              return (
                <div key={product.id} style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
                  <div style={{ height: '220px', background: 'var(--black-05)', position: 'relative' }}>
                    <img src={product.images[0] || "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=600&q=80"} alt={product.name} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                    <span style={{ position: 'absolute', top: '10px', right: '10px', background: product.stock ? 'var(--red)' : 'var(--black)', color: 'var(--white)', padding: '4px 10px', borderRadius: '4px', fontSize: '11px', fontFamily: 'var(--font-heading)' }}>
                      {product.stock ? 'IN STOCK' : 'ORDER'}
                    </span>
                  </div>
                  <div style={{ padding: '20px', display: 'flex', flexDirection: 'column', flex: 1, justifyContent: 'space-between' }}>
                    <div>
                      <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', color: 'var(--red)', fontWeight: 600, marginBottom: '6px' }}>
                        <span>{catName}</span>
                        {product.partNumber && <span style={{ color: 'var(--black-50)' }}>#{product.partNumber}</span>}
                      </div>
                      <h3 style={{ fontSize: '18px', margin: '0 0 8px', color: 'var(--black)' }}>{product.name}</h3>
                      <p style={{ fontSize: '13px', color: 'var(--black-70)', marginBottom: '14px', lineHeight: 1.5 }}>{product.summary}</p>
                    </div>
                    <div>
                      <div style={{ fontSize: '20px', fontFamily: 'var(--font-heading)', color: 'var(--black)', fontWeight: 700, marginBottom: '14px' }}>
                        {formatKes(product.price)}
                      </div>
                      <div style={{ display: 'flex', gap: '10px' }}>
                        <button
                          onClick={() => {
                            searchParams.set('product', product.id);
                            setSearchParams(searchParams);
                          }}
                          style={{
                            flex: 1,
                            background: 'var(--black)',
                            color: 'var(--white)',
                            textAlign: 'center',
                            padding: '10px',
                            borderRadius: '24px',
                            fontFamily: 'var(--font-heading)',
                            fontSize: '13px',
                            cursor: 'pointer'
                          }}
                        >
                          DETAILS
                        </button>
                        <a
                          href={waOrderUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          style={{
                            background: '#25D366',
                            color: 'var(--white)',
                            padding: '10px 16px',
                            borderRadius: '24px',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)'
                          }}
                          title="Order via WhatsApp"
                        >
                          <WhatsAppVectorIcon tint="var(--white)" size={16} />
                        </a>
                      </div>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Product Detail Modal */}
      {activeModalProduct && (
        <div style={{ position: 'fixed', inset: 0, zIndex: 2000, background: 'rgba(17,17,17,0.8)', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '20px' }} onClick={closeModal}>
          <div style={{ background: 'var(--white)', width: '100%', maxWidth: '720px', borderRadius: '8px', overflow: 'hidden', boxShadow: 'var(--sh-lg)', maxHeight: '90vh', overflowY: 'auto' }} onClick={e => e.stopPropagation()}>
            <div style={{ height: '300px', background: 'var(--black-05)', position: 'relative' }}>
              <img src={activeModalProduct.images[0]} alt={activeModalProduct.name} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
              <button onClick={closeModal} style={{ position: 'absolute', top: '16px', right: '16px', background: 'var(--red)', color: 'var(--white)', width: '40px', height: '40px', borderRadius: '50%', cursor: 'pointer', fontSize: '18px', fontWeight: 700 }}>×</button>
            </div>
            <div style={{ padding: '30px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
                <span style={{ color: 'var(--red)', fontFamily: 'var(--font-heading)', fontSize: '13px', fontWeight: 600 }}>
                  {siteData.categories.find(c => c.id === activeModalProduct.categoryId)?.name}
                </span>
                {activeModalProduct.partNumber && <span style={{ fontSize: '13px', color: 'var(--black-50)' }}>Part No: #{activeModalProduct.partNumber}</span>}
              </div>
              <h2 style={{ fontSize: '26px', marginBottom: '12px' }}>{activeModalProduct.name}</h2>
              <div style={{ fontSize: '24px', fontFamily: 'var(--font-heading)', color: 'var(--black)', fontWeight: 700, marginBottom: '20px' }}>
                {formatKes(activeModalProduct.price)}
              </div>
              <p style={{ color: 'var(--black-70)', fontSize: '15px', lineHeight: 1.7, marginBottom: '24px' }}>
                {activeModalProduct.description || activeModalProduct.summary}
              </p>
              {activeModalProduct.models?.length > 0 && (
                <div style={{ marginBottom: '24px' }}>
                  <h4 style={{ fontSize: '14px', marginBottom: '8px' }}>Compatible Models:</h4>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                    {activeModalProduct.models.map((m, i) => (
                      <span key={i} style={{ background: 'var(--black-05)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', fontWeight: 500 }}>{m}</span>
                    ))}
                  </div>
                </div>
              )}
              <a
                href={buildWhatsAppUrl(siteData.site.whatsapp, buildProductWhatsAppMessage(activeModalProduct, 'Parts Desk'))}
                target="_blank"
                rel="noopener noreferrer"
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  gap: '10px',
                  background: '#25D366',
                  color: 'var(--white)',
                  padding: '14px',
                  borderRadius: '24px',
                  fontFamily: 'var(--font-heading)',
                  fontSize: '15px',
                  fontWeight: 600,
                  boxShadow: '0 4px 12px rgba(37, 211, 102, 0.25)',
                  width: '100%'
                }}
              >
                <WhatsAppVectorIcon tint="var(--white)" size={20} />
                <span>ORDER VIA WHATSAPP CHAT</span>
              </a>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
