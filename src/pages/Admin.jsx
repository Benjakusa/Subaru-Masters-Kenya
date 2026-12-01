import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { formatKes } from '../utils/helpers';

export function Admin() {
  const { siteData, isAdminAuthenticated, verifyAdminPassword, logoutAdmin, exportDataJson, importDataJson, dispatch, showToast } = useSite();
  const navigate = useNavigate();
  const [passwordInput, setPasswordInput] = useState('');
  const [activeTab, setActiveTab] = useState('products');

  // Editor states
  const [editProduct, setEditProduct] = useState(null);
  const [editService, setEditService] = useState(null);
  const [editCategory, setEditCategory] = useState(null);
  const [editSlide, setEditSlide] = useState(null);
  const [editReview, setEditReview] = useState(null);
  const [importJsonText, setimportJsonText] = useState('');

  if (!isAdminAuthenticated) {
    return (
      <div style={{ minHeight: '80vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'var(--black)', padding: '20px' }}>
        <div style={{ background: 'var(--white)', width: '100%', maxWidth: '440px', padding: '40px', borderRadius: '8px', boxShadow: 'var(--sh-lg)' }}>
          <h2 style={{ fontSize: '28px', marginBottom: '8px' }}>Admin Studio Sign In</h2>
          <p style={{ color: 'var(--black-70)', fontSize: '14px', marginBottom: '24px' }}>
            Enter admin password (try <code style={{ color: 'var(--red)', fontWeight: 700 }}>@Kisumu2010</code>) to manage products, pricing, and site content.
          </p>
          <form onSubmit={e => { e.preventDefault(); verifyAdminPassword(passwordInput); }} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <input
              type="password"
              placeholder="Admin Password"
              value={passwordInput}
              onChange={e => setPasswordInput(e.target.value)}
              style={{ width: '100%', padding: '12px 16px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '15px' }}
            />
            <button
              type="submit"
              style={{
                background: 'var(--red)',
                color: 'var(--white)',
                padding: '14px',
                borderRadius: '4px',
                fontFamily: 'var(--font-heading)',
                fontSize: '15px',
                fontWeight: 600,
                boxShadow: 'var(--sh-red)',
                cursor: 'pointer'
              }}
            >
              UNLOCK ADMIN STUDIO
            </button>
            <button
              type="button"
              onClick={() => navigate('/')}
              style={{ background: 'transparent', color: 'var(--black)', fontSize: '14px', cursor: 'pointer', textAlign: 'center' }}
            >
              ← Back to Public Site
            </button>
          </form>
        </div>
      </div>
    );
  }

  const site = siteData.site;

  return (
    <div style={{ background: 'var(--black-05)', minHeight: '100vh', paddingBottom: '80px' }}>
      {/* Admin Header */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', padding: '20px 30px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', boxShadow: 'var(--sh-md)' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          <button onClick={() => navigate('/')} style={{ color: 'var(--white-75)', fontSize: '14px', cursor: 'pointer' }}>← Site</button>
          <h1 style={{ fontSize: '22px', color: 'var(--white)' }}>SMK Admin Studio</h1>
        </div>
        <div style={{ display: 'flex', gap: '12px' }}>
          <button onClick={exportDataJson} style={{ background: 'var(--red)', color: 'var(--white)', padding: '8px 16px', borderRadius: '4px', fontSize: '13px', fontFamily: 'var(--font-heading)', cursor: 'pointer' }}>Export JSON</button>
          <button onClick={logoutAdmin} style={{ background: 'rgba(255,255,255,0.1)', color: 'var(--white)', padding: '8px 16px', borderRadius: '4px', fontSize: '13px', fontFamily: 'var(--font-heading)', cursor: 'pointer' }}>Lock Admin</button>
        </div>
      </div>

      <div style={{ maxWidth: '1280px', margin: '40px auto 0', padding: '0 20px' }}>
        {/* Navigation Tabs */}
        <div style={{ display: 'flex', gap: '10px', overflowX: 'auto', marginBottom: '30px', paddingBottom: '10px' }}>
          {[
            { id: 'products', label: `Products (${siteData.products.length})` },
            { id: 'categories', label: `Categories (${siteData.categories.length})` },
            { id: 'services', label: `Services (${siteData.services.length})` },
            { id: 'slides', label: `Slides (${siteData.slides.length})` },
            { id: 'reviews', label: `Reviews (${siteData.reviews.length})` },
            { id: 'settings', label: 'Site Settings & Backup' }
          ].map(tab => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              style={{
                background: activeTab === tab.id ? 'var(--red)' : 'var(--white)',
                color: activeTab === tab.id ? 'var(--white)' : 'var(--black)',
                padding: '10px 20px',
                borderRadius: '4px',
                fontFamily: 'var(--font-heading)',
                fontSize: '14px',
                fontWeight: 600,
                cursor: 'pointer',
                boxShadow: 'var(--sh-sm)',
                whiteSpace: 'nowrap'
              }}
            >
              {tab.label.toUpperCase()}
            </button>
          ))}
        </div>

        {/* Tab Content: Products */}
        {activeTab === 'products' && (
          <div style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
              <h2 style={{ fontSize: '24px' }}>Spare Parts Catalog</h2>
              <button
                onClick={() => setEditProduct({ id: `prod_${Date.now()}`, name: '', categoryId: siteData.categories[0]?.id || '', price: 5000, stock: true, models: [SUBARU_MODELS[0]], partNumber: '', summary: '', description: '', images: ['https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=600&q=80'], featured: true, published: true, created: Date.now() })}
                style={{ background: 'var(--red)', color: 'var(--white)', padding: '10px 20px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '13px', cursor: 'pointer' }}
              >
                + Add New Spare Part
              </button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.products.map(p => (
                <div key={p.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px', background: 'var(--black-05)', borderRadius: '6px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '14px' }}>
                    <div style={{ width: '50px', height: '50px', borderRadius: '4px', background: 'var(--white)', overflow: 'hidden' }}>
                      <img src={p.images[0]} alt={p.name} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                    </div>
                    <div>
                      <h4 style={{ fontSize: '16px', color: 'var(--black)' }}>{p.name}</h4>
                      <p style={{ fontSize: '12px', color: 'var(--red)', fontWeight: 600 }}>{formatKes(p.price)} • {p.stock ? 'In Stock' : 'Out'} • {p.published ? 'Published' : 'Hidden'}</p>
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '8px' }}>
                    <button onClick={() => setEditProduct(p)} style={{ background: 'var(--black)', color: 'var(--white)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', cursor: 'pointer' }}>Edit</button>
                    <button onClick={() => { dispatch({ type: 'DELETE_PRODUCT', payload: p.id }); showToast("Product deleted"); }} style={{ background: 'var(--red)', color: 'var(--white)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', cursor: 'pointer' }}>Delete</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Categories */}
        {activeTab === 'categories' && (
          <div style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
              <h2 style={{ fontSize: '24px' }}>Part Categories</h2>
              <button
                onClick={() => setEditCategory({ id: `cat_${Date.now()}`, name: '', slug: '', order: siteData.categories.length + 1, published: true })}
                style={{ background: 'var(--red)', color: 'var(--white)', padding: '10px 20px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '13px', cursor: 'pointer' }}
              >
                + Add Category
              </button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.categories.map(c => (
                <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px', background: 'var(--black-05)', borderRadius: '6px' }}>
                  <div>
                    <h4 style={{ fontSize: '16px' }}>{c.name}</h4>
                    <p style={{ fontSize: '12px', color: 'var(--black-70)' }}>Slug: {c.slug} • Order: {c.order}</p>
                  </div>
                  <div style={{ display: 'flex', gap: '8px' }}>
                    <button onClick={() => setEditCategory(c)} style={{ background: 'var(--black)', color: 'var(--white)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', cursor: 'pointer' }}>Edit</button>
                    <button onClick={() => { dispatch({ type: 'DELETE_CATEGORY', payload: { categoryId: c.id, moveToCategoryId: null } }); showToast("Category deleted"); }} style={{ background: 'var(--red)', color: 'var(--white)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', cursor: 'pointer' }}>Delete</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Services */}
        {activeTab === 'services' && (
          <div style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px' }}>
            <h2 style={{ fontSize: '24px', marginBottom: '20px' }}>Workshop Services</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.services.map(s => (
                <div key={s.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px', background: 'var(--black-05)', borderRadius: '6px' }}>
                  <div>
                    <h4 style={{ fontSize: '16px' }}>{s.title}</h4>
                    <p style={{ fontSize: '12px', color: 'var(--red)' }}>{s.category}</p>
                  </div>
                  <button onClick={() => setEditService(s)} style={{ background: 'var(--black)', color: 'var(--white)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', cursor: 'pointer' }}>Edit</button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Slides */}
        {activeTab === 'slides' && (
          <div style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px' }}>
            <h2 style={{ fontSize: '24px', marginBottom: '20px' }}>Hero Carousel Slides</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.slides.map((slide, idx) => (
                <div key={slide.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px', background: 'var(--black-05)', borderRadius: '6px' }}>
                  <div>
                    <h4 style={{ fontSize: '16px' }}>{slide.headline}</h4>
                    <p style={{ fontSize: '12px', color: 'var(--black-70)' }}>{slide.text}</p>
                  </div>
                  <div style={{ display: 'flex', gap: '6px' }}>
                    <button onClick={() => dispatch({ type: 'MOVE_SLIDE', payload: { index: idx, delta: -1 } })} style={{ background: 'var(--black)', color: 'var(--white)', padding: '6px 10px', borderRadius: '4px', fontSize: '12px' }}>↑</button>
                    <button onClick={() => dispatch({ type: 'MOVE_SLIDE', payload: { index: idx, delta: 1 } })} style={{ background: 'var(--black)', color: 'var(--white)', padding: '6px 10px', borderRadius: '4px', fontSize: '12px' }}>↓</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Reviews */}
        {activeTab === 'reviews' && (
          <div style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px' }}>
            <h2 style={{ fontSize: '24px', marginBottom: '20px' }}>Customer Reviews</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.reviews.map(r => (
                <div key={r.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px', background: 'var(--black-05)', borderRadius: '6px' }}>
                  <div>
                    <h4 style={{ fontSize: '16px' }}>{r.name} ({r.rating}★)</h4>
                    <p style={{ fontSize: '12px', color: 'var(--black-70)' }}>{r.car} • {r.service}</p>
                  </div>
                  <button onClick={() => { dispatch({ type: 'DELETE_REVIEW', payload: r.id }); showToast("Review removed"); }} style={{ background: 'var(--red)', color: 'var(--white)', padding: '6px 12px', borderRadius: '4px', fontSize: '12px', cursor: 'pointer' }}>Delete</button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Settings & Backup */}
        {activeTab === 'settings' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
            <div style={{ background: 'var(--white)', borderRadius: '8px', boxShadow: 'var(--sh-md)', padding: '30px' }}>
              <h2 style={{ fontSize: '24px', marginBottom: '16px' }}>Site Configuration & Backup</h2>
              <p style={{ color: 'var(--black-70)', fontSize: '14px', marginBottom: '20px' }}>
                Export your complete site data JSON backup or restore from a previously exported JSON file.
              </p>
              <div style={{ display: 'flex', gap: '14px', marginBottom: '30px' }}>
                <button onClick={exportDataJson} style={{ background: 'var(--red)', color: 'var(--white)', padding: '12px 24px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '14px', cursor: 'pointer', boxShadow: 'var(--sh-red)' }}>
                  Download JSON Backup
                </button>
                <button onClick={() => { dispatch({ type: 'RESET_SEED' }); showToast("Reset to default Subaru Master Mechanics Kenya catalog"); }} style={{ background: 'var(--black)', color: 'var(--white)', padding: '12px 24px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '14px', cursor: 'pointer' }}>
                  Reset to Default Data
                </button>
              </div>

              <h3 style={{ fontSize: '18px', marginBottom: '10px' }}>Import JSON Backup</h3>
              <textarea
                rows={4}
                placeholder="Paste valid JSON backup text here..."
                value={importJsonText}
                onChange={e => setimportJsonText(e.target.value)}
                style={{ width: '100%', padding: '12px', background: 'var(--black-05)', borderRadius: '4px', fontSize: '13px', marginBottom: '12px' }}
              />
              <button
                onClick={() => {
                  if (importDataJson(importJsonText)) setimportJsonText('');
                }}
                style={{ background: 'var(--black)', color: 'var(--white)', padding: '10px 20px', borderRadius: '4px', fontFamily: 'var(--font-heading)', fontSize: '13px', cursor: 'pointer' }}
              >
                Validate & Import JSON
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Product Editor Modal */}
      {editProduct && (
        <div style={{ position: 'fixed', inset: 0, zIndex: 3000, background: 'rgba(17,17,17,0.8)', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '20px' }}>
          <div style={{ background: 'var(--white)', width: '100%', maxWidth: '600px', borderRadius: '8px', padding: '30px', maxHeight: '90vh', overflowY: 'auto' }}>
            <h3 style={{ fontSize: '22px', marginBottom: '20px' }}>{editProduct.id ? 'Edit Spare Part' : 'New Spare Part'}</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              <div>
                <label style={{ fontSize: '12px', fontFamily: 'var(--font-heading)' }}>Product Name</label>
                <input type="text" value={editProduct.name} onChange={e => setEditProduct({ ...editProduct, name: e.target.value })} style={{ width: '100%', padding: '10px', background: 'var(--black-05)', borderRadius: '4px' }} />
              </div>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
                <div>
                  <label style={{ fontSize: '12px', fontFamily: 'var(--font-heading)' }}>Price (KES)</label>
                  <input type="number" value={editProduct.price} onChange={e => setEditProduct({ ...editProduct, price: Number(e.target.value) })} style={{ width: '100%', padding: '10px', background: 'var(--black-05)', borderRadius: '4px' }} />
                </div>
                <div>
                  <label style={{ fontSize: '12px', fontFamily: 'var(--font-heading)' }}>Category</label>
                  <select value={editProduct.categoryId} onChange={e => setEditProduct({ ...editProduct, categoryId: e.target.value })} style={{ width: '100%', padding: '10px', background: 'var(--black-05)', borderRadius: '4px' }}>
                    {siteData.categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </div>
              </div>
              <div>
                <label style={{ fontSize: '12px', fontFamily: 'var(--font-heading)' }}>Part Number</label>
                <input type="text" value={editProduct.partNumber} onChange={e => setEditProduct({ ...editProduct, partNumber: e.target.value })} style={{ width: '100%', padding: '10px', background: 'var(--black-05)', borderRadius: '4px' }} />
              </div>
              <div>
                <label style={{ fontSize: '12px', fontFamily: 'var(--font-heading)' }}>Summary</label>
                <input type="text" value={editProduct.summary} onChange={e => setEditProduct({ ...editProduct, summary: e.target.value })} style={{ width: '100%', padding: '10px', background: 'var(--black-05)', borderRadius: '4px' }} />
              </div>
              <div>
                <label style={{ fontSize: '12px', fontFamily: 'var(--font-heading)' }}>Image URL</label>
                <input type="text" value={editProduct.images[0] || ''} onChange={e => setEditProduct({ ...editProduct, images: [e.target.value] })} style={{ width: '100%', padding: '10px', background: 'var(--black-05)', borderRadius: '4px' }} />
              </div>
              <div style={{ display: 'flex', gap: '14px', alignItems: 'center' }}>
                <label><input type="checkbox" checked={editProduct.stock} onChange={e => setEditProduct({ ...editProduct, stock: e.target.checked })} /> In Stock</label>
                <label><input type="checkbox" checked={editProduct.published} onChange={e => setEditProduct({ ...editProduct, published: e.target.checked })} /> Published</label>
              </div>
              <div style={{ display: 'flex', gap: '10px', marginTop: '10px' }}>
                <button onClick={() => { dispatch({ type: 'UPSERT_PRODUCT', payload: editProduct }); setEditProduct(null); showToast("Product saved successfully"); }} style={{ flex: 1, background: 'var(--red)', color: 'var(--white)', padding: '12px', borderRadius: '4px', fontFamily: 'var(--font-heading)', cursor: 'pointer' }}>SAVE PRODUCT</button>
                <button onClick={() => setEditProduct(null)} style={{ background: 'var(--black-05)', padding: '12px 20px', borderRadius: '4px', cursor: 'pointer' }}>Cancel</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
