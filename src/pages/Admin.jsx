import React, { useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSite } from '../context/SiteContext';
import { formatKes } from '../utils/helpers';
import { SUBARU_MODELS } from '../data/seedData';
import { FloatingInput } from '../components/FloatingInput';
import { Icon } from '../components/Icon';
import { BlogEditorModal } from '../components/BlogEditorModal';
import { compressImageToDataUrl, formatArticleDate, validateImageFile } from '../utils/blogHelpers';
import { useModalFocusTrap } from '../utils/springSystem';

function ToggleSwitch({ checked, onChange, label }) {
  return (
    <label className="spring-switch-wrap">
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        aria-label={label}
        className="spring-switch"
        onClick={() => onChange(!checked)}
      />
      <span style={{ fontSize: 'var(--font-sm)', fontWeight: 500 }}>{label}</span>
    </label>
  );
}

function ImageUploadField({ value, onChange, label = 'Image URL / Upload Image' }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
      <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', alignItems: 'stretch' }}>
        <div style={{ flex: '1 1 200px', minWidth: 0 }}>
          <FloatingInput
            label={label}
            value={value || ''}
            onChange={e => onChange(e.target.value)}
            placeholder="https://... or upload from device"
          />
        </div>
        <label
          className="btn btn-secondary btn-sm"
          style={{ alignSelf: 'center', minHeight: '46px', whiteSpace: 'nowrap' }}
        >
          <span>Upload File</span>
          <input
            type="file"
            accept="image/png,image/jpeg,image/webp"
            style={{ display: 'none' }}
            onChange={async e => {
              const file = e.target.files?.[0];
              if (!file) return;
              const check = validateImageFile(file);
              if (!check.valid) return;
              try {
                const compressed = await compressImageToDataUrl(file);
                onChange(compressed);
              } catch {
                // ignore invalid image
              }
            }}
          />
        </label>
      </div>
      {value && (
        <div style={{ width: '90px', height: '60px', borderRadius: 'var(--radius-sm)', overflow: 'hidden', background: 'var(--black-05)', border: '1px solid var(--black-15)' }}>
          <img src={value} alt="Preview" style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }} />
        </div>
      )}
    </div>
  );
}

export function Admin() {
  const {
    siteData,
    isAdminAuthenticated,
    cloudConfigured,
    cloudSession,
    isCloudAdmin,
    cloudSyncStatus,
    cloudSeeded,
    hasUnsyncedLocalChanges,
    markUnsyncedLocalChanges,
    connectGoogleCloudAdmin,
    connectEmailCloudAdmin,
    disconnectCloudAdmin,
    syncSeedCatalogToCloud,
    reloadFromCloud,
    verifyAdminPassword,
    logoutAdmin,
    exportDataJson,
    importDataJson,
    saveBlogArticle,
    deleteBlogArticle,
    toggleBlogStatus,
    saveProduct,
    deleteProduct,
    saveCategory,
    deleteCategory,
    saveSlide,
    deleteSlide,
    deleteReview,
    dispatch,
    showToast
  } = useSite();
  const navigate = useNavigate();
  const [passwordInput, setPasswordInput] = useState('');
  const [loginError, setLoginError] = useState('');
  const [activeTab, setActiveTab] = useState('products');
  const [showEmailCloudForm, setShowEmailCloudForm] = useState(false);
  const [cloudEmail, setCloudEmail] = useState('');
  const [cloudPass, setCloudPass] = useState('');

  // Editor states
  const [editProduct, setEditProduct] = useState(null);
  const [editCategory, setEditCategory] = useState(null);
  const [editSlide, setEditSlide] = useState(null);
  const [editBlog, setEditBlog] = useState(null);
  const [confirmDeleteBlog, setConfirmDeleteBlog] = useState(null);
  const [blogSearch, setBlogSearch] = useState('');
  const [blogStatusFilter, setBlogStatusFilter] = useState('all');
  const [blogPage, setBlogPage] = useState(1);
  const [importJsonText, setimportJsonText] = useState('');

  const productModalRef = useRef(null);
  const categoryModalRef = useRef(null);
  const slideModalRef = useRef(null);
  const deleteBlogModalRef = useRef(null);

  useModalFocusTrap(Boolean(editProduct), () => setEditProduct(null), productModalRef);
  useModalFocusTrap(Boolean(editCategory), () => setEditCategory(null), categoryModalRef);
  useModalFocusTrap(Boolean(editSlide), () => setEditSlide(null), slideModalRef);
  useModalFocusTrap(Boolean(confirmDeleteBlog), () => setConfirmDeleteBlog(null), deleteBlogModalRef);

  if (!isAdminAuthenticated) {
    const handleLoginSubmit = e => {
      e.preventDefault();
      const authenticated = verifyAdminPassword(passwordInput);
      if (!authenticated) {
        setLoginError('Wrong password');
      } else {
        setLoginError('');
      }
    };

    return (
      <div className="admin-login-screen">
        <div className="admin-login-card hero-headline">
          <h2 className="admin-login-title">Welcome Back</h2>
          <form onSubmit={handleLoginSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <FloatingInput
              label="Password"
              type="password"
              hasError={Boolean(loginError)}
              value={passwordInput}
              onChange={e => {
                setPasswordInput(e.target.value);
                if (loginError) setLoginError('');
              }}
              autoComplete="current-password"
            />
            {loginError && (
              <p className="admin-login-error" role="alert">
                {loginError}
              </p>
            )}
            <button type="submit" className="btn btn-primary btn-block">
              Login
            </button>
          </form>
        </div>
      </div>
    );
  }

  return (
    <div style={{ background: 'var(--black-05)', minHeight: '100vh', paddingBottom: 'clamp(40px, 6vw, 80px)' }}>
      {/* Admin Header */}
      <div style={{ background: 'var(--black)', color: 'var(--white)', boxShadow: 'var(--sh-md)' }}>
        <div
          className="container"
          style={{
            paddingBlock: '16px',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: '12px',
            flexWrap: 'wrap'
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', flexWrap: 'wrap' }}>
            <button
              type="button"
              onClick={() => navigate('/')}
              className="btn btn-sm"
              style={{ background: 'rgba(255,255,255,0.1)', color: 'var(--white)' }}
            >
              <Icon name="arrowLeft" size={16} />
              <span>Site</span>
            </button>
            <h1 style={{ fontSize: 'var(--font-h3)', color: 'var(--white)', marginBottom: 0 }}>SMK Admin Studio</h1>
          </div>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <button type="button" onClick={exportDataJson} className="btn btn-primary btn-sm">
              Export JSON
            </button>
            <button
              type="button"
              onClick={logoutAdmin}
              className="btn btn-sm"
              style={{ background: 'rgba(255,255,255,0.12)', color: 'var(--white)' }}
            >
              Lock Admin
            </button>
          </div>
        </div>
      </div>

      <div className="container" style={{ marginTop: 'clamp(20px, 4vw, 36px)' }}>
        {/* Firebase Cloud Sync Bar */}
        <div
          className="card-padded"
          style={{
            marginBottom: '20px',
            padding: '14px 18px',
            display: 'flex',
            flexDirection: 'column',
            gap: '12px',
            borderLeft: `4px solid ${isCloudAdmin && !hasUnsyncedLocalChanges && cloudSeeded ? '#25D366' : 'var(--red)'}`
          }}
        >
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
            <div>
              <div style={{ fontSize: 'var(--font-sm)', fontWeight: 700, color: 'var(--black)' }}>
                {!cloudConfigured
                  ? 'Firebase Cloud Sync: Not Configured (Local Browser Storage Only)'
                  : isCloudAdmin
                    ? hasUnsyncedLocalChanges
                      ? `Cloud Admin Connected (${cloudSession?.email || 'Admin'}) — Unsynced Browser Changes`
                      : `Firebase Cloud Sync Active (${cloudSession?.email || 'Admin'})`
                    : 'Local Browser Mode Only — Connect Cloud Admin to Publish Globally'}
              </div>
              <div style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)' }}>
                {!cloudConfigured
                  ? 'Add VITE_FIREBASE_API_KEY, VITE_FIREBASE_PROJECT_ID, and VITE_FIREBASE_APP_ID in .env or Vercel Environment Variables.'
                  : isCloudAdmin
                    ? hasUnsyncedLocalChanges
                      ? 'You have edits stored only in this browser. Click "Publish Local Changes" so all other browsers see them.'
                      : `Status: ${cloudSyncStatus}${cloudSeeded ? ' • Live for all visitors' : ' • Cloud database not seeded yet — click Publish to Cloud'}`
                    : 'Any edits made right now are saved ONLY in this browser. Sign in with your workshop admin Google account (twinsistersgraphics@gmail.com) or Email to publish changes to all visitors and devices.'}
              </div>
            </div>

            {cloudConfigured && (
              <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                {!isCloudAdmin ? (
                  <>
                    <button type="button" onClick={connectGoogleCloudAdmin} className="btn btn-primary btn-sm">
                      Connect Google Admin
                    </button>
                    <button
                      type="button"
                      onClick={() => setShowEmailCloudForm(prev => !prev)}
                      className="btn btn-outline btn-sm"
                    >
                      Email Sign-In
                    </button>
                  </>
                ) : (
                  <>
                    <button type="button" onClick={syncSeedCatalogToCloud} className="btn btn-primary btn-sm">
                      {hasUnsyncedLocalChanges || !cloudSeeded ? 'Publish Local Changes to Cloud' : 'Sync All Data to Cloud'}
                    </button>
                    <button type="button" onClick={() => reloadFromCloud(null, null, { forceOverwrite: true })} className="btn btn-outline btn-sm">
                      Refresh from Cloud
                    </button>
                    <button type="button" onClick={disconnectCloudAdmin} className="btn btn-secondary btn-sm">
                      Disconnect
                    </button>
                  </>
                )}
              </div>
            )}
          </div>

          {cloudConfigured && !isCloudAdmin && showEmailCloudForm && (
            <form
              onSubmit={async e => {
                e.preventDefault();
                const ok = await connectEmailCloudAdmin(cloudEmail, cloudPass);
                if (ok) {
                  setShowEmailCloudForm(false);
                  setCloudPass('');
                }
              }}
              style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', alignItems: 'center', paddingTop: '8px', borderTop: '1px solid var(--black-05)' }}
            >
              <div style={{ flex: '1 1 180px' }}>
                <FloatingInput label="Firebase Admin Email" type="email" value={cloudEmail} onChange={e => setCloudEmail(e.target.value)} required />
              </div>
              <div style={{ flex: '1 1 160px' }}>
                <FloatingInput label="Firebase Password" type="password" value={cloudPass} onChange={e => setCloudPass(e.target.value)} required />
              </div>
              <button type="submit" className="btn btn-primary btn-sm">
                Sign In to Cloud
              </button>
            </form>
          )}
        </div>

        {/* Navigation Tabs */}
        <div role="tablist" aria-label="Admin sections" style={{ display: 'flex', gap: '8px', overflowX: 'auto', marginBottom: '24px', paddingBlock: '6px' }}>
          {[
            { id: 'products', label: `Products (${siteData.products.length})` },
            { id: 'blogs', label: `Blog Articles (${(siteData.blogs || []).length})` },
            { id: 'categories', label: `Categories (${siteData.categories.length})` },
            { id: 'services', label: `Services (${siteData.services.length})` },
            { id: 'slides', label: `Hero Slides (${siteData.slides.length})` },
            { id: 'reviews', label: `Reviews (${siteData.reviews.length})` },
            { id: 'settings', label: 'Site Settings & Backup' }
          ].map(tab => (
            <button
              key={tab.id}
              type="button"
              role="tab"
              aria-selected={activeTab === tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`tab ${activeTab === tab.id ? 'is-selected' : ''}`}
              style={{ whiteSpace: 'nowrap', flexShrink: 0 }}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* Tab Content: Products */}
        {activeTab === 'products' && (
          <div className="card-padded">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginBottom: '20px' }}>
              <h2 style={{ marginBottom: 0 }}>Spare Parts Catalog</h2>
              <button
                type="button"
                onClick={() =>
                  setEditProduct({
                    id: `prod_${Date.now()}`,
                    name: '',
                    categoryId: siteData.categories[0]?.id || '',
                    price: 5000,
                    stock: true,
                    models: [SUBARU_MODELS[0]],
                    partNumber: '',
                    summary: '',
                    description: '',
                    images: ['https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=600&q=80'],
                    featured: true,
                    published: true,
                    created: Date.now()
                  })
                }
                className="btn btn-primary btn-sm"
              >
                <Icon name="plus" size={16} />
                <span>Add New Spare Part</span>
              </button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.products.map(p => (
                <div
                  key={p.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    flexWrap: 'wrap',
                    gap: '12px',
                    padding: '14px',
                    background: 'var(--black-05)',
                    borderRadius: 'var(--radius-sm)'
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: '12px', flex: '1 1 220px', minWidth: 0 }}>
                    <div style={{ width: '50px', height: '50px', flexShrink: 0, borderRadius: 'var(--radius-sm)', background: 'var(--white)', overflow: 'hidden' }}>
                      <img src={p.images[0]} alt={p.name} style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }} />
                    </div>
                    <div style={{ minWidth: 0 }}>
                      <h4 style={{ fontSize: 'var(--font-md)', color: 'var(--black)', marginBottom: '2px' }}>{p.name}</h4>
                      <p style={{ fontSize: 'var(--font-xs)', color: 'var(--red)', fontWeight: 600, marginBottom: 0 }}>
                        {formatKes(p.price)} • {p.stock ? 'In Stock' : 'Out'} • {p.published ? 'Published' : 'Hidden'}
                      </p>
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '8px', flexShrink: 0 }}>
                    <button type="button" onClick={() => setEditProduct(p)} className="btn btn-secondary btn-sm">
                      Edit
                    </button>
                    <button
                      type="button"
                      onClick={() => deleteProduct(p.id)}
                      className="btn btn-primary btn-sm"
                    >
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Blog Articles */}
        {activeTab === 'blogs' && (() => {
          const allBlogs = Array.isArray(siteData.blogs) ? siteData.blogs : [];
          const filteredBlogs = allBlogs
            .filter(b => {
              const q = blogSearch.toLowerCase();
              const matchesQuery =
                b.title.toLowerCase().includes(q) ||
                b.author.toLowerCase().includes(q) ||
                b.briefDescription.toLowerCase().includes(q);
              const matchesStatus = blogStatusFilter === 'all' || b.status === blogStatusFilter;
              return matchesQuery && matchesStatus;
            })
            .slice()
            .sort((a, b) => new Date(b.updatedAt || b.createdAt).getTime() - new Date(a.updatedAt || a.createdAt).getTime());

          const perPage = 6;
          const totalBlogPages = Math.max(1, Math.ceil(filteredBlogs.length / perPage));
          const safeBlogPage = Math.min(blogPage, totalBlogPages);
          const pagedBlogs = filteredBlogs.slice((safeBlogPage - 1) * perPage, safeBlogPage * perPage);

          return (
            <div className="card-padded">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginBottom: '20px' }}>
                <div>
                  <h2 style={{ marginBottom: '4px' }}>Blog Articles Management</h2>
                  <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>
                    Create, publish, unpublish, and edit articles shown on Reviews &amp; Blogs and the Homepage preview.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() =>
                    setEditBlog({
                      id: `blog_${Date.now()}`,
                      title: '',
                      author: '',
                      briefDescription: '',
                      content: '',
                      featuredImage: '',
                      status: 'draft'
                    })
                  }
                  className="btn btn-primary btn-sm"
                >
                  <Icon name="plus" size={16} />
                  <span>Create New Blog</span>
                </button>
              </div>

              <div className="grid-2-1" style={{ marginBottom: '18px' }}>
                <FloatingInput
                  label="Search Articles"
                  placeholder="Search by title, author, or summary..."
                  value={blogSearch}
                  onChange={e => {
                    setBlogSearch(e.target.value);
                    setBlogPage(1);
                  }}
                />
                <FloatingInput
                  label="Filter Status"
                  asSelect
                  value={blogStatusFilter}
                  onChange={e => {
                    setBlogStatusFilter(e.target.value);
                    setBlogPage(1);
                  }}
                >
                  <option value="all">All Statuses</option>
                  <option value="published">Published</option>
                  <option value="draft">Draft</option>
                </FloatingInput>
              </div>

              {pagedBlogs.length === 0 ? (
                <div style={{ textAlign: 'center', padding: '32px 16px', background: 'var(--black-05)', borderRadius: 'var(--radius-sm)' }}>
                  <p style={{ color: 'var(--black-70)', marginBottom: 0 }}>No articles match your current filter.</p>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                  {pagedBlogs.map(blog => (
                    <div
                      key={blog.id}
                      style={{
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        flexWrap: 'wrap',
                        gap: '12px',
                        padding: '14px',
                        background: 'var(--black-05)',
                        borderRadius: 'var(--radius-sm)'
                      }}
                    >
                      <div style={{ display: 'flex', alignItems: 'center', gap: '12px', flex: '1 1 240px', minWidth: 0 }}>
                        <div style={{ width: '68px', height: '48px', flexShrink: 0, borderRadius: 'var(--radius-sm)', background: 'var(--white)', overflow: 'hidden' }}>
                          {blog.featuredImage && (
                            <img src={blog.featuredImage} alt={blog.title} style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }} />
                          )}
                        </div>
                        <div style={{ minWidth: 0 }}>
                          <h4 style={{ fontSize: 'var(--font-md)', color: 'var(--black)', marginBottom: '4px' }}>{blog.title}</h4>
                          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', alignItems: 'center', fontSize: 'var(--font-xs)', color: 'var(--black-70)' }}>
                            <span>{blog.author}</span>
                            <span>•</span>
                            <span>{formatArticleDate(blog.publishedAt || blog.createdAt)}</span>
                            <span
                              className="badge"
                              style={{
                                background: blog.status === 'published' ? 'var(--red)' : 'var(--black)',
                                color: 'var(--white)',
                                padding: '2px 8px',
                                fontSize: '0.7rem'
                              }}
                            >
                              {blog.status === 'published' ? 'Published' : 'Draft'}
                            </span>
                          </div>
                        </div>
                      </div>
                      <div style={{ display: 'flex', gap: '8px', alignItems: 'center', flexWrap: 'wrap', flexShrink: 0 }}>
                        <ToggleSwitch
                          label={blog.status === 'published' ? 'Published' : 'Draft'}
                          checked={blog.status === 'published'}
                          onChange={checked => toggleBlogStatus(blog.id, checked ? 'published' : 'draft')}
                        />
                        <button type="button" onClick={() => setEditBlog(blog)} className="btn btn-secondary btn-sm">
                          Edit
                        </button>
                        <button type="button" onClick={() => setConfirmDeleteBlog(blog)} className="btn btn-primary btn-sm">
                          Delete
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}

              {totalBlogPages > 1 && (
                <nav className="pg" aria-label="Admin blog pagination">
                  <button
                    type="button"
                    disabled={safeBlogPage <= 1}
                    onClick={() => setBlogPage(p => Math.max(1, p - 1))}
                    aria-label="Previous page"
                  >
                    <Icon name="chevronLeft" size={16} />
                  </button>
                  {Array.from({ length: totalBlogPages }).map((_, i) => {
                    const pNum = i + 1;
                    return (
                      <button
                        key={pNum}
                        type="button"
                        onClick={() => setBlogPage(pNum)}
                        className={safeBlogPage === pNum ? 'is-active' : ''}
                      >
                        {pNum}
                      </button>
                    );
                  })}
                  <button
                    type="button"
                    disabled={safeBlogPage >= totalBlogPages}
                    onClick={() => setBlogPage(p => Math.min(totalBlogPages, p + 1))}
                    aria-label="Next page"
                  >
                    <Icon name="chevronRight" size={16} />
                  </button>
                </nav>
              )}
            </div>
          );
        })()}

        {/* Tab Content: Categories */}
        {activeTab === 'categories' && (
          <div className="card-padded">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginBottom: '20px' }}>
              <h2 style={{ marginBottom: 0 }}>Part Categories</h2>
              <button
                type="button"
                onClick={() => setEditCategory({ id: `cat_${Date.now()}`, name: '', slug: '', order: siteData.categories.length + 1, published: true })}
                className="btn btn-primary btn-sm"
              >
                <Icon name="plus" size={16} />
                <span>Add Category</span>
              </button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.categories.map(c => (
                <div
                  key={c.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    flexWrap: 'wrap',
                    gap: '12px',
                    padding: '14px',
                    background: 'var(--black-05)',
                    borderRadius: 'var(--radius-sm)'
                  }}
                >
                  <div style={{ flex: '1 1 200px', minWidth: 0 }}>
                    <h4 style={{ fontSize: 'var(--font-md)', marginBottom: '2px' }}>{c.name}</h4>
                    <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>
                      Slug: {c.slug} • Order: {c.order}
                    </p>
                  </div>
                  <div style={{ display: 'flex', gap: '8px', flexShrink: 0 }}>
                    <button type="button" onClick={() => setEditCategory(c)} className="btn btn-secondary btn-sm">
                      Edit
                    </button>
                    <button
                      type="button"
                      onClick={() => deleteCategory(c.id)}
                      className="btn btn-primary btn-sm"
                    >
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Services */}
        {activeTab === 'services' && (
          <div className="card-padded">
            <h2 style={{ marginBottom: '20px' }}>Workshop Services</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.services.map(s => (
                <div
                  key={s.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    flexWrap: 'wrap',
                    gap: '10px',
                    padding: '14px',
                    background: 'var(--black-05)',
                    borderRadius: 'var(--radius-sm)'
                  }}
                >
                  <div>
                    <h4 style={{ fontSize: 'var(--font-md)', marginBottom: '2px' }}>{s.title}</h4>
                    <p style={{ fontSize: 'var(--font-xs)', color: 'var(--red)', marginBottom: 0 }}>{s.category}</p>
                  </div>
                  <span className="badge" style={{ background: 'var(--white)', color: 'var(--black)' }}>Active Service Bay</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Slides (Hero Carousel) */}
        {activeTab === 'slides' && (
          <div className="card-padded">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginBottom: '20px' }}>
              <div>
                <h2 style={{ marginBottom: '4px' }}>Hero Carousel Slides</h2>
                <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>
                  Upload hero images, customize headlines, and manage carousel slides on the home page.
                </p>
              </div>
              <button
                type="button"
                onClick={() =>
                  setEditSlide({
                    id: `slide_${Date.now()}`,
                    headline: '',
                    text: '',
                    image: 'https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=1600&q=80',
                    btn1Label: 'Book Service',
                    btn1Link: 'contact',
                    btn2Label: 'Shop Spare Parts',
                    btn2Link: 'parts',
                    published: true
                  })
                }
                className="btn btn-primary btn-sm"
              >
                <Icon name="plus" size={16} />
                <span>Add Hero Slide</span>
              </button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              {siteData.slides.map((slide, idx) => (
                <div
                  key={slide.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    flexWrap: 'wrap',
                    gap: '12px',
                    padding: '14px',
                    background: 'var(--black-05)',
                    borderRadius: 'var(--radius-sm)'
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: '12px', flex: '1 1 240px', minWidth: 0 }}>
                    <div style={{ width: '80px', height: '50px', flexShrink: 0, borderRadius: 'var(--radius-sm)', background: 'var(--white)', overflow: 'hidden' }}>
                      <img src={slide.image} alt={slide.headline} style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }} />
                    </div>
                    <div style={{ minWidth: 0 }}>
                      <h4 style={{ fontSize: 'var(--font-md)', marginBottom: '2px' }}>{slide.headline}</h4>
                      <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>{slide.text}</p>
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '8px', alignItems: 'center', flexWrap: 'wrap' }}>
                    <button type="button" onClick={() => setEditSlide(slide)} className="btn btn-secondary btn-sm">
                      Edit
                    </button>
                    <button
                      type="button"
                      onClick={() => deleteSlide(slide.id)}
                      className="btn btn-primary btn-sm"
                    >
                      Delete
                    </button>
                    <button
                      type="button"
                      onClick={() => dispatch({ type: 'MOVE_SLIDE', payload: { index: idx, delta: -1 } })}
                      className="btn btn-secondary btn-icon btn-sm"
                      aria-label="Move slide up"
                    >
                      <Icon name="arrowUp" size={14} />
                    </button>
                    <button
                      type="button"
                      onClick={() => dispatch({ type: 'MOVE_SLIDE', payload: { index: idx, delta: 1 } })}
                      className="btn btn-secondary btn-icon btn-sm"
                      aria-label="Move slide down"
                    >
                      <Icon name="arrowDown" size={14} />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Reviews */}
        {activeTab === 'reviews' && (
          <div className="card-padded">
            <h2 style={{ marginBottom: '20px' }}>Customer Reviews</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {siteData.reviews.map(r => (
                <div
                  key={r.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    flexWrap: 'wrap',
                    gap: '12px',
                    padding: '14px',
                    background: 'var(--black-05)',
                    borderRadius: 'var(--radius-sm)'
                  }}
                >
                  <div>
                    <h4 style={{ fontSize: 'var(--font-md)', marginBottom: '2px', display: 'flex', alignItems: 'center', gap: '6px', flexWrap: 'wrap' }}>
                      <span>{r.name}</span>
                      <span style={{ display: 'inline-flex', alignItems: 'center', gap: '2px', fontSize: 'var(--font-xs)', color: 'var(--black-70)' }}>
                        ({r.rating} <Icon name="star" size={12} fill="#FFC107" stroke="#FFC107" />)
                      </span>
                    </h4>
                    <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-70)', marginBottom: 0 }}>
                      {r.car} • {r.service}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => deleteReview(r.id)}
                    className="btn btn-primary btn-sm"
                  >
                    Delete
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab Content: Settings & Backup */}
        {activeTab === 'settings' && (
          <div className="card-padded">
            <h2 style={{ marginBottom: '12px' }}>Site Configuration &amp; Backup</h2>
            <p style={{ color: 'var(--black-70)', marginBottom: '18px' }}>
              Export your complete site data JSON backup or restore from a previously exported JSON file.
            </p>
            <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap', marginBottom: '28px' }}>
              <button type="button" onClick={exportDataJson} className="btn btn-primary">
                Download JSON Backup
              </button>
              <button
                type="button"
                onClick={() => {
                  dispatch({ type: 'RESET_SEED' });
                  markUnsyncedLocalChanges(true);
                  showToast('Reset locally — click Publish Local Changes to sync to all browsers');
                }}
                className="btn btn-secondary"
              >
                Reset to Default Data
              </button>
            </div>

            <h3 style={{ marginBottom: '14px' }}>Import JSON Backup</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              <FloatingInput
                label="JSON Backup Text"
                asTextarea
                rows={4}
                placeholder="Paste valid JSON backup text here..."
                value={importJsonText}
                onChange={e => setimportJsonText(e.target.value)}
              />
              <div>
                <button
                  type="button"
                  onClick={() => {
                    if (importDataJson(importJsonText)) setimportJsonText('');
                  }}
                  className="btn btn-secondary"
                >
                  Validate &amp; Import JSON
                </button>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Product Editor Modal */}
      {editProduct && (
        <div className="modal-backdrop" onClick={() => setEditProduct(null)}>
          <div
            ref={productModalRef}
            className="modal-panel"
            style={{ maxWidth: '600px', padding: 'clamp(18px, 4vw, 30px)' }}
            role="dialog"
            aria-modal="true"
            aria-label="Edit Spare Part"
            onClick={e => e.stopPropagation()}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', gap: '12px' }}>
              <h3 style={{ marginBottom: 0 }}>
                {editProduct.id?.startsWith('prod_') && siteData.products.some(p => p.id === editProduct.id) ? 'Edit Spare Part' : 'New Spare Part'}
              </h3>
              <button
                type="button"
                onClick={() => setEditProduct(null)}
                className="btn btn-outline btn-icon btn-sm modal-close-btn"
                aria-label="Close modal"
              >
                <Icon name="close" size={16} />
              </button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <FloatingInput
                label="Product Name"
                value={editProduct.name}
                onChange={e => setEditProduct({ ...editProduct, name: e.target.value })}
              />
              <div className="grid-2">
                <FloatingInput
                  label="Price (KES)"
                  type="number"
                  value={editProduct.price}
                  onChange={e => setEditProduct({ ...editProduct, price: Number(e.target.value) })}
                />
                <FloatingInput
                  label="Category"
                  asSelect
                  value={editProduct.categoryId}
                  onChange={e => setEditProduct({ ...editProduct, categoryId: e.target.value })}
                >
                  {siteData.categories.map(c => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </FloatingInput>
              </div>
              <FloatingInput
                label="Part Number"
                value={editProduct.partNumber}
                onChange={e => setEditProduct({ ...editProduct, partNumber: e.target.value })}
              />
              <FloatingInput
                label="Summary"
                value={editProduct.summary}
                onChange={e => setEditProduct({ ...editProduct, summary: e.target.value })}
              />
              <ImageUploadField
                label="Product Image"
                value={editProduct.images[0] || ''}
                onChange={val => setEditProduct({ ...editProduct, images: [val] })}
              />
              <div style={{ display: 'flex', gap: '20px', alignItems: 'center', flexWrap: 'wrap' }}>
                <ToggleSwitch
                  label="In Stock"
                  checked={Boolean(editProduct.stock)}
                  onChange={val => setEditProduct({ ...editProduct, stock: val })}
                />
                <ToggleSwitch
                  label="Published"
                  checked={Boolean(editProduct.published)}
                  onChange={val => setEditProduct({ ...editProduct, published: val })}
                />
              </div>
              <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', marginTop: '6px' }}>
                <button
                  type="button"
                  onClick={() => {
                    saveProduct(editProduct);
                    setEditProduct(null);
                  }}
                  className="btn btn-primary"
                  style={{ flex: 1 }}
                >
                  Save Product
                </button>
                <button type="button" onClick={() => setEditProduct(null)} className="btn btn-outline modal-close-btn">
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Category Editor Modal */}
      {editCategory && (
        <div className="modal-backdrop" onClick={() => setEditCategory(null)}>
          <div
            ref={categoryModalRef}
            className="modal-panel"
            style={{ maxWidth: '480px', padding: 'clamp(18px, 4vw, 30px)' }}
            role="dialog"
            aria-modal="true"
            aria-label="Edit Category"
            onClick={e => e.stopPropagation()}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', gap: '12px' }}>
              <h3 style={{ marginBottom: 0 }}>
                {siteData.categories.some(c => c.id === editCategory.id) ? 'Edit Category' : 'New Category'}
              </h3>
              <button
                type="button"
                onClick={() => setEditCategory(null)}
                className="btn btn-outline btn-icon btn-sm modal-close-btn"
                aria-label="Close modal"
              >
                <Icon name="close" size={16} />
              </button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <FloatingInput
                label="Category Name"
                value={editCategory.name}
                onChange={e => setEditCategory({ ...editCategory, name: e.target.value })}
              />
              <FloatingInput
                label="Slug"
                value={editCategory.slug}
                onChange={e => setEditCategory({ ...editCategory, slug: e.target.value })}
              />
              <FloatingInput
                label="Display Order"
                type="number"
                value={editCategory.order}
                onChange={e => setEditCategory({ ...editCategory, order: Number(e.target.value) })}
              />
              <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', marginTop: '6px' }}>
                <button
                  type="button"
                  onClick={() => {
                    saveCategory(editCategory);
                    setEditCategory(null);
                  }}
                  className="btn btn-primary"
                  style={{ flex: 1 }}
                >
                  Save Category
                </button>
                <button type="button" onClick={() => setEditCategory(null)} className="btn btn-outline modal-close-btn">
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Slide Editor Modal */}
      {editSlide && (
        <div className="modal-backdrop" onClick={() => setEditSlide(null)}>
          <div
            ref={slideModalRef}
            className="modal-panel"
            style={{ maxWidth: '600px', padding: 'clamp(18px, 4vw, 30px)' }}
            role="dialog"
            aria-modal="true"
            aria-label="Edit Hero Slide"
            onClick={e => e.stopPropagation()}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', gap: '12px' }}>
              <h3 style={{ marginBottom: 0 }}>
                {siteData.slides.some(s => s.id === editSlide.id) ? 'Edit Hero Slide' : 'New Hero Slide'}
              </h3>
              <button
                type="button"
                onClick={() => setEditSlide(null)}
                className="btn btn-outline btn-icon btn-sm modal-close-btn"
                aria-label="Close modal"
              >
                <Icon name="close" size={16} />
              </button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <FloatingInput
                label="Headline"
                value={editSlide.headline}
                onChange={e => setEditSlide({ ...editSlide, headline: e.target.value })}
              />
              <FloatingInput
                label="Subtitle / Text"
                asTextarea
                rows={3}
                value={editSlide.text}
                onChange={e => setEditSlide({ ...editSlide, text: e.target.value })}
              />
              <ImageUploadField
                label="Hero Slide Background Image"
                value={editSlide.image}
                onChange={val => setEditSlide({ ...editSlide, image: val })}
              />
              <div className="grid-2">
                <FloatingInput
                  label="Button 1 Label"
                  value={editSlide.btn1Label}
                  onChange={e => setEditSlide({ ...editSlide, btn1Label: e.target.value })}
                />
                <FloatingInput
                  label="Button 1 Link (contact, parts, etc.)"
                  value={editSlide.btn1Link}
                  onChange={e => setEditSlide({ ...editSlide, btn1Link: e.target.value })}
                />
              </div>
              <div className="grid-2">
                <FloatingInput
                  label="Button 2 Label"
                  value={editSlide.btn2Label}
                  onChange={e => setEditSlide({ ...editSlide, btn2Label: e.target.value })}
                />
                <FloatingInput
                  label="Button 2 Link"
                  value={editSlide.btn2Link}
                  onChange={e => setEditSlide({ ...editSlide, btn2Link: e.target.value })}
                />
              </div>
              <div>
                <ToggleSwitch
                  label="Published"
                  checked={editSlide.published !== false}
                  onChange={val => setEditSlide({ ...editSlide, published: val })}
                />
              </div>
              <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', marginTop: '6px' }}>
                <button
                  type="button"
                  onClick={() => {
                    saveSlide(editSlide);
                    setEditSlide(null);
                  }}
                  className="btn btn-primary"
                  style={{ flex: 1 }}
                >
                  Save Hero Slide
                </button>
                <button type="button" onClick={() => setEditSlide(null)} className="btn btn-outline modal-close-btn">
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
      {/* Blog Create / Edit Modal */}
      {editBlog && (
        <BlogEditorModal
          article={editBlog}
          existingBlogs={siteData.blogs || []}
          onSave={saveBlogArticle}
          onClose={() => setEditBlog(null)}
        />
      )}

      {/* Delete Blog Confirmation Modal */}
      {confirmDeleteBlog && (
        <div className="modal-backdrop" onClick={() => setConfirmDeleteBlog(null)}>
          <div
            ref={deleteBlogModalRef}
            className="modal-panel"
            style={{ maxWidth: '420px', padding: 'clamp(18px, 4vw, 28px)' }}
            role="dialog"
            aria-modal="true"
            aria-label="Confirm delete article"
            onClick={e => e.stopPropagation()}
          >
            <h3 style={{ marginBottom: '10px' }}>Delete Article?</h3>
            <p style={{ color: 'var(--black-70)', marginBottom: '20px' }}>
              Are you sure you want to permanently delete <strong>{confirmDeleteBlog.title}</strong>?
            </p>
            <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
              <button
                type="button"
                onClick={() => {
                  deleteBlogArticle(confirmDeleteBlog.id);
                  setConfirmDeleteBlog(null);
                }}
                className="btn btn-primary"
                style={{ flex: 1 }}
              >
                Confirm Delete
              </button>
              <button type="button" onClick={() => setConfirmDeleteBlog(null)} className="btn btn-outline modal-close-btn">
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
