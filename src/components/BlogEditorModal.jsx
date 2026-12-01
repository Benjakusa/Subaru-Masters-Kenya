import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  MAX_BRIEF_WORDS,
  compressImageToDataUrl,
  countWords,
  generateUniqueSlug,
  sanitizeArticleHtml,
  stripHtml,
  validateImageFile
} from '../utils/blogHelpers';
import { FloatingInput } from './FloatingInput';
import { Icon } from './Icon';
import { useModalFocusTrap } from '../utils/springSystem';

export function BlogEditorModal({ article, existingBlogs, onSave, onClose }) {
  const isEditing = Boolean(article?.id && existingBlogs.some(b => b.id === article.id));

  const [title, setTitle] = useState(article?.title || '');
  const [author, setAuthor] = useState(article?.author || '');
  const [briefDescription, setBriefDescription] = useState(article?.briefDescription || '');
  const [featuredImage, setFeaturedImage] = useState(article?.featuredImage || '');
  const [status, setStatus] = useState(article?.status === 'published' ? 'published' : 'draft');
  const [content, setContent] = useState(article?.content || '<p></p>');
  const [errors, setErrors] = useState({});
  const [imageError, setImageError] = useState('');

  // Inline link/image insertion bars inside the rich-text editor
  const [linkPromptOpen, setLinkPromptOpen] = useState(false);
  const [linkUrl, setLinkUrl] = useState('');
  const [inlineImgOpen, setInlineImgOpen] = useState(false);
  const [inlineImgUrl, setInlineImgUrl] = useState('');

  const modalRef = useRef(null);
  const editorRef = useRef(null);

  useModalFocusTrap(Boolean(article), onClose, modalRef);

  useEffect(() => {
    if (editorRef.current && editorRef.current.innerHTML !== (article?.content || '')) {
      editorRef.current.innerHTML = article?.content || '';
    }
  }, [article?.id]);

  const wordCount = countWords(briefDescription);
  const wordLimitExceeded = wordCount > MAX_BRIEF_WORDS;
  const previewSlug = useMemo(
    () => generateUniqueSlug(title || 'new-article', existingBlogs, article?.id),
    [title, existingBlogs, article?.id]
  );

  const execCommand = (cmd, value = null) => {
    editorRef.current?.focus();
    document.execCommand(cmd, false, value);
    if (editorRef.current) {
      setContent(editorRef.current.innerHTML);
      if (errors.content) setErrors(prev => ({ ...prev, content: null }));
    }
  };

  const handleFeaturedImageUpload = async e => {
    const file = e.target.files?.[0];
    if (!file) return;
    const check = validateImageFile(file);
    if (!check.valid) {
      setImageError(check.error);
      return;
    }
    setImageError('');
    try {
      const compressed = await compressImageToDataUrl(file);
      setFeaturedImage(compressed);
      setErrors(prev => ({ ...prev, featuredImage: null }));
    } catch {
      setImageError('Could not process image file.');
    }
  };

  const handleInlineImageUpload = async e => {
    const file = e.target.files?.[0];
    if (!file) return;
    const check = validateImageFile(file);
    if (!check.valid) {
      setImageError(check.error);
      return;
    }
    setImageError('');
    try {
      const compressed = await compressImageToDataUrl(file, 960, 140_000);
      execCommand('insertImage', compressed);
      setInlineImgOpen(false);
    } catch {
      setImageError('Could not process inline image file.');
    }
  };

  const handleInsertLink = () => {
    const cleanUrl = linkUrl.trim();
    if (cleanUrl && /^(https?:|mailto:|\/)/i.test(cleanUrl)) {
      execCommand('createLink', cleanUrl);
    }
    setLinkUrl('');
    setLinkPromptOpen(false);
  };

  const handleInsertInlineImageUrl = () => {
    const cleanUrl = inlineImgUrl.trim();
    if (cleanUrl && /^(https?:|\/)/i.test(cleanUrl)) {
      execCommand('insertImage', cleanUrl);
    }
    setInlineImgUrl('');
    setInlineImgOpen(false);
  };

  const submitWithStatus = targetStatus => {
    const currentHtml = editorRef.current ? editorRef.current.innerHTML : content;
    const sanitized = sanitizeArticleHtml(currentHtml);

    const nextErrors = {};
    if (!title.trim()) nextErrors.title = 'Article title is required.';
    if (!author.trim()) nextErrors.author = 'Author name is required.';
    if (!briefDescription.trim()) {
      nextErrors.briefDescription = 'Brief description is required.';
    } else if (countWords(briefDescription) > MAX_BRIEF_WORDS) {
      nextErrors.briefDescription = `Brief description must be ${MAX_BRIEF_WORDS} words or fewer.`;
    }
    if (!stripHtml(sanitized)) nextErrors.content = 'Full article content is required.';
    if (!featuredImage.trim()) nextErrors.featuredImage = 'Featured image is required.';

    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors);
      return;
    }

    const res = onSave({
      id: article?.id,
      title,
      author,
      briefDescription,
      content: sanitized,
      featuredImage,
      status: targetStatus,
      createdAt: article?.createdAt,
      publishedAt: article?.publishedAt
    });

    if (res?.ok) {
      onClose();
    } else if (res?.errors) {
      setErrors(res.errors);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div
        ref={modalRef}
        className="modal-panel"
        style={{ maxWidth: '720px', padding: 'clamp(16px, 4vw, 30px)' }}
        role="dialog"
        aria-modal="true"
        aria-label={isEditing ? 'Edit Blog Article' : 'Create New Blog Article'}
        onClick={e => e.stopPropagation()}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '12px', marginBottom: '20px' }}>
          <div>
            <h3 style={{ marginBottom: '2px' }}>{isEditing ? 'Edit Blog Article' : 'Create New Blog Article'}</h3>
            <p style={{ fontSize: 'var(--font-xs)', color: 'var(--black-50)', marginBottom: 0 }}>
              URL Slug: <code>/blog/{previewSlug}</code>
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="btn btn-outline btn-icon btn-sm modal-close-btn"
            aria-label="Close modal"
          >
            <Icon name="close" size={16} />
          </button>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          {/* A. Featured Image */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
            <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', alignItems: 'stretch' }}>
              <div style={{ flex: '1 1 220px', minWidth: 0 }}>
                <FloatingInput
                  label="Featured Image URL or Upload *"
                  hasError={Boolean(errors.featuredImage || imageError)}
                  value={featuredImage}
                  onChange={e => {
                    setFeaturedImage(e.target.value);
                    setErrors(prev => ({ ...prev, featuredImage: null }));
                    setImageError('');
                  }}
                  placeholder="https://... or upload PNG/JPG/WebP (max 2MB)"
                />
              </div>
              <label
                className="btn btn-secondary btn-sm"
                style={{ alignSelf: 'center', minHeight: '46px', whiteSpace: 'nowrap' }}
              >
                <Icon name="image" size={15} />
                <span>{featuredImage ? 'Replace Image' : 'Upload Image'}</span>
                <input
                  type="file"
                  accept="image/png,image/jpeg,image/webp"
                  style={{ display: 'none' }}
                  onChange={handleFeaturedImageUpload}
                />
              </label>
            </div>
            {(errors.featuredImage || imageError) && (
              <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', fontWeight: 600 }}>
                {imageError || errors.featuredImage}
              </span>
            )}
            {featuredImage && (
              <div
                style={{
                  width: '100%',
                  maxWidth: '280px',
                  aspectRatio: '16 / 10',
                  borderRadius: 'var(--radius-sm)',
                  overflow: 'hidden',
                  border: '1px solid var(--black-15)',
                  background: 'var(--black-05)'
                }}
              >
                <img src={featuredImage} alt="Featured preview" style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }} />
              </div>
            )}
          </div>

          {/* B. Article Title & C. Author Name */}
          <div className="grid-2">
            <div>
              <FloatingInput
                label="Article Title"
                required
                hasError={Boolean(errors.title)}
                value={title}
                onChange={e => {
                  setTitle(e.target.value);
                  setErrors(prev => ({ ...prev, title: null }));
                }}
                placeholder="e.g. Forester Timing Belt Guide"
              />
              {errors.title && (
                <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', marginTop: '4px', display: 'block', fontWeight: 600 }}>
                  {errors.title}
                </span>
              )}
            </div>

            <div>
              <FloatingInput
                label="Author Name"
                required
                hasError={Boolean(errors.author)}
                value={author}
                onChange={e => {
                  setAuthor(e.target.value);
                  setErrors(prev => ({ ...prev, author: null }));
                }}
                placeholder="e.g. Ben Jakusa"
              />
              {errors.author && (
                <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', marginTop: '4px', display: 'block', fontWeight: 600 }}>
                  {errors.author}
                </span>
              )}
            </div>
          </div>

          {/* D. Brief Description (max 20 words + live counter) */}
          <div>
            <FloatingInput
              label={`Brief Description (Max ${MAX_BRIEF_WORDS} words)`}
              required
              asTextarea
              rows={2}
              hasError={Boolean(errors.briefDescription) || wordLimitExceeded}
              value={briefDescription}
              onChange={e => {
                setBriefDescription(e.target.value);
                setErrors(prev => ({ ...prev, briefDescription: null }));
              }}
              placeholder="Concise summary shown on cards..."
            />
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '4px', gap: '8px', flexWrap: 'wrap' }}>
              <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', fontWeight: 600 }}>
                {errors.briefDescription || (wordLimitExceeded ? `Exceeded ${MAX_BRIEF_WORDS}-word limit` : '')}
              </span>
              <span
                aria-live="polite"
                style={{
                  fontSize: 'var(--font-xs)',
                  fontWeight: 700,
                  color: wordLimitExceeded ? 'var(--red)' : 'var(--black-70)'
                }}
              >
                {wordCount}/{MAX_BRIEF_WORDS}
              </span>
            </div>
          </div>

          {/* E. Full Article Content (Rich-Text Editor) */}
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '6px' }}>
              <label style={{ fontSize: 'var(--font-xs)', fontWeight: 700, color: 'var(--black)' }}>
                Full Article Content *
              </label>
            </div>
            <div className={`rte-wrapper ${errors.content ? 'has-error' : ''}`}>
              <div className="rte-toolbar" role="toolbar" aria-label="Article formatting">
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('formatBlock', 'h2')}>
                  H2
                </button>
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('formatBlock', 'h3')}>
                  H3
                </button>
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('formatBlock', 'p')}>
                  P
                </button>
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('bold')} aria-label="Bold">
                  <Icon name="bold" size={14} />
                </button>
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('italic')} aria-label="Italic">
                  <Icon name="italic" size={14} />
                </button>
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('insertUnorderedList')} aria-label="Bullet list">
                  <Icon name="list" size={14} />
                </button>
                <button type="button" className="rte-tool-btn" onMouseDown={e => e.preventDefault()} onClick={() => execCommand('insertOrderedList')} aria-label="Numbered list">
                  <Icon name="listOrdered" size={14} />
                </button>
                <button
                  type="button"
                  className="rte-tool-btn"
                  onMouseDown={e => e.preventDefault()}
                  onClick={() => {
                    setLinkPromptOpen(prev => !prev);
                    setInlineImgOpen(false);
                  }}
                  aria-label="Insert link"
                >
                  <Icon name="link" size={14} />
                </button>
                <button
                  type="button"
                  className="rte-tool-btn"
                  onMouseDown={e => e.preventDefault()}
                  onClick={() => {
                    setInlineImgOpen(prev => !prev);
                    setLinkPromptOpen(false);
                  }}
                  aria-label="Insert image"
                >
                  <Icon name="image" size={14} />
                </button>
              </div>

              {linkPromptOpen && (
                <div style={{ padding: '8px 10px', background: 'var(--black-05)', borderBottom: '1px solid var(--black-15)', display: 'flex', gap: '8px', flexWrap: 'wrap', alignItems: 'center' }}>
                  <input
                    type="url"
                    value={linkUrl}
                    onChange={e => setLinkUrl(e.target.value)}
                    placeholder="https://example.com"
                    spellCheck={false}
                    style={{ flex: '1 1 180px', padding: '7px 10px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--black-15)', outline: 'none', boxShadow: 'none' }}
                  />
                  <button type="button" className="btn btn-primary btn-sm" onClick={handleInsertLink}>
                    Insert Link
                  </button>
                </div>
              )}

              {inlineImgOpen && (
                <div style={{ padding: '8px 10px', background: 'var(--black-05)', borderBottom: '1px solid var(--black-15)', display: 'flex', gap: '8px', flexWrap: 'wrap', alignItems: 'center' }}>
                  <input
                    type="url"
                    value={inlineImgUrl}
                    onChange={e => setInlineImgUrl(e.target.value)}
                    placeholder="https://... image URL"
                    spellCheck={false}
                    style={{ flex: '1 1 160px', padding: '7px 10px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--black-15)', outline: 'none', boxShadow: 'none' }}
                  />
                  <button type="button" className="btn btn-primary btn-sm" onClick={handleInsertInlineImageUrl}>
                    Add URL
                  </button>
                  <label className="btn btn-secondary btn-sm">
                    <span>Upload</span>
                    <input type="file" accept="image/png,image/jpeg,image/webp" style={{ display: 'none' }} onChange={handleInlineImageUpload} />
                  </label>
                </div>
              )}

              <div
                ref={editorRef}
                contentEditable
                suppressContentEditableWarning
                spellCheck={false}
                className="rte-editor"
                data-placeholder="Write the full Subaru maintenance or diagnostic article here..."
                onInput={e => {
                  setContent(e.currentTarget.innerHTML);
                  if (errors.content) setErrors(prev => ({ ...prev, content: null }));
                }}
              />
            </div>
            {errors.content && (
              <span style={{ color: 'var(--red)', fontSize: 'var(--font-xs)', marginTop: '4px', display: 'block', fontWeight: 600 }}>
                {errors.content}
              </span>
            )}
          </div>

          {/* F. Publication Status */}
          <FloatingInput
            label="Publication Status"
            asSelect
            value={status}
            onChange={e => setStatus(e.target.value)}
          >
            <option value="draft">Draft (Hidden from public)</option>
            <option value="published">Published (Visible on Blog &amp; Homepage)</option>
          </FloatingInput>

          {/* Modal Actions */}
          <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', marginTop: '4px' }}>
            <button
              type="button"
              onClick={() => submitWithStatus('draft')}
              className="btn btn-secondary"
            >
              Save Draft
            </button>
            <button
              type="button"
              onClick={() => submitWithStatus('published')}
              className="btn btn-primary"
              style={{ flex: 1 }}
            >
              {isEditing ? (status === 'published' ? 'Update Article' : 'Publish') : 'Publish'}
            </button>
            <button type="button" onClick={onClose} className="btn btn-outline modal-close-btn">
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
