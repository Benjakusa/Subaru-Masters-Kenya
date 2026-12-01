const DEFAULT_DATABASE_ID = 'ai-studio-android-smksubar-3524ec75-f4ac-4583-a385-a15664647e82';
const CLOUD_AUTH_STORAGE_KEY = 'smk_firebase_auth_v1';

export function getFirebaseConfig() {
  return {
    apiKey: (import.meta.env.VITE_FIREBASE_API_KEY || '').trim(),
    projectId: (import.meta.env.VITE_FIREBASE_PROJECT_ID || '').trim(),
    databaseId: (import.meta.env.VITE_FIREBASE_DATABASE_ID || DEFAULT_DATABASE_ID).trim() || '(default)',
    googleClientId: (import.meta.env.VITE_GOOGLE_CLIENT_ID || '').trim()
  };
}

export function isFirebaseConfigured() {
  const cfg = getFirebaseConfig();
  return Boolean(cfg.apiKey && cfg.projectId);
}

function getFirestoreBaseUrl() {
  const { projectId, databaseId } = getFirebaseConfig();
  return `https://firestore.googleapis.com/v1/projects/${encodeURIComponent(projectId)}/databases/${encodeURIComponent(databaseId)}/documents`;
}

function getDocFullPath(collectionId, docId) {
  const { projectId, databaseId } = getFirebaseConfig();
  return `projects/${projectId}/databases/${databaseId}/documents/${collectionId}/${docId}`;
}

export function loadStoredCloudAuth() {
  try {
    const raw = localStorage.getItem(CLOUD_AUTH_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed && parsed.idToken && parsed.uid) return parsed;
  } catch {
    // ignore storage errors
  }
  return null;
}

export function saveStoredCloudAuth(session) {
  try {
    if (!session) {
      localStorage.removeItem(CLOUD_AUTH_STORAGE_KEY);
    } else {
      localStorage.setItem(CLOUD_AUTH_STORAGE_KEY, JSON.stringify(session));
    }
  } catch {
    // ignore storage errors
  }
}

export async function refreshCloudSession(session) {
  const { apiKey } = getFirebaseConfig();
  if (!apiKey || !session?.refreshToken) return null;
  if (session.expiresAt && Date.now() < session.expiresAt - 60_000) {
    return session;
  }
  const res = await fetch(`https://securetoken.googleapis.com/v1/token?key=${encodeURIComponent(apiKey)}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'refresh_token',
      refresh_token: session.refreshToken
    })
  });
  if (!res.ok) return null;
  const data = await res.json();
  const updated = {
    ...session,
    idToken: data.id_token,
    refreshToken: data.refresh_token || session.refreshToken,
    uid: data.user_id || session.uid,
    expiresAt: Date.now() + Number(data.expires_in || 3600) * 1000
  };
  saveStoredCloudAuth(updated);
  return updated;
}

export async function signInWithFirebaseEmail(email, password) {
  const { apiKey } = getFirebaseConfig();
  if (!apiKey) throw new Error('Firebase API key not configured');
  const res = await fetch(
    `https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${encodeURIComponent(apiKey)}`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password, returnSecureToken: true })
    }
  );
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data?.error?.message || 'Authentication failed');
  }
  const session = {
    uid: data.localId,
    email: data.email,
    idToken: data.idToken,
    refreshToken: data.refreshToken,
    expiresAt: Date.now() + Number(data.expiresIn || 3600) * 1000
  };
  saveStoredCloudAuth(session);
  return session;
}

export function signInWithGooglePopup() {
  const { apiKey, googleClientId } = getFirebaseConfig();
  if (!apiKey) return Promise.reject(new Error('Firebase API key not configured'));
  if (!googleClientId) {
    return Promise.reject(new Error('VITE_GOOGLE_CLIENT_ID is not configured'));
  }

  return new Promise((resolve, reject) => {
    const nonce = Math.random().toString(36).slice(2) + Date.now().toString(36);
    const redirectUri = `${window.location.origin}${window.location.pathname}`;
    const authUrl = new URL('https://accounts.google.com/o/oauth2/v2/auth');
    authUrl.searchParams.set('client_id', googleClientId);
    authUrl.searchParams.set('redirect_uri', redirectUri);
    authUrl.searchParams.set('response_type', 'id_token');
    authUrl.searchParams.set('scope', 'openid email profile');
    authUrl.searchParams.set('nonce', nonce);
    authUrl.searchParams.set('prompt', 'select_account');

    const popup = window.open(authUrl.toString(), 'smk_google_auth', 'width=500,height=620');
    if (!popup) {
      reject(new Error('Popup blocked. Please allow popups for Google sign-in.'));
      return;
    }

    const timer = setInterval(async () => {
      try {
        if (popup.closed) {
          clearInterval(timer);
          reject(new Error('Google sign-in cancelled'));
          return;
        }
        if (popup.location.origin === window.location.origin && popup.location.hash) {
          const params = new URLSearchParams(popup.location.hash.substring(1));
          const idToken = params.get('id_token');
          const err = params.get('error');
          if (idToken || err) {
            clearInterval(timer);
            popup.close();
            if (err || !idToken) {
              reject(new Error(err || 'Missing Google ID token'));
              return;
            }
            const fbRes = await fetch(
              `https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=${encodeURIComponent(apiKey)}`,
              {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                  postBody: `id_token=${encodeURIComponent(idToken)}&providerId=google.com`,
                  requestUri: redirectUri,
                  returnIdpCredential: true,
                  returnSecureToken: true
                })
              }
            );
            const fbData = await fbRes.json();
            if (!fbRes.ok) {
              reject(new Error(fbData?.error?.message || 'Firebase Google sign-in failed'));
              return;
            }
            const session = {
              uid: fbData.localId,
              email: fbData.email,
              idToken: fbData.idToken,
              refreshToken: fbData.refreshToken,
              expiresAt: Date.now() + Number(fbData.expiresIn || 3600) * 1000
            };
            saveStoredCloudAuth(session);
            resolve(session);
          }
        }
      } catch {
        // Popup is still on accounts.google.com cross-origin; keep polling
      }
    }, 250);
  });
}

function toFsValue(val) {
  if (val === null || val === undefined) return { nullValue: null };
  if (typeof val === 'boolean') return { booleanValue: val };
  if (typeof val === 'number') {
    if (Number.isInteger(val)) return { integerValue: String(val) };
    return { doubleValue: val };
  }
  if (typeof val === 'string') return { stringValue: val };
  if (Array.isArray(val)) {
    return { arrayValue: val.length > 0 ? { values: val.map(toFsValue) } : {} };
  }
  if (typeof val === 'object') {
    const fields = {};
    for (const [k, v] of Object.entries(val)) {
      if (v !== undefined) fields[k] = toFsValue(v);
    }
    return { mapValue: { fields } };
  }
  return { stringValue: String(val) };
}

function fromFsValue(v) {
  if (!v || typeof v !== 'object') return undefined;
  if ('stringValue' in v) return v.stringValue;
  if ('integerValue' in v) return Number(v.integerValue);
  if ('doubleValue' in v) return Number(v.doubleValue);
  if ('booleanValue' in v) return Boolean(v.booleanValue);
  if ('timestampValue' in v) return v.timestampValue;
  if ('nullValue' in v) return null;
  if ('arrayValue' in v) return (v.arrayValue.values || []).map(fromFsValue);
  if ('mapValue' in v) {
    const obj = {};
    for (const [k, mv] of Object.entries(v.mapValue.fields || {})) {
      obj[k] = fromFsValue(mv);
    }
    return obj;
  }
  return undefined;
}

function docToObject(doc) {
  if (!doc || !doc.name) return null;
  const id = doc.name.split('/').pop();
  const obj = { id };
  for (const [k, v] of Object.entries(doc.fields || {})) {
    obj[k] = fromFsValue(v);
  }
  return obj;
}

function toFsFields(obj) {
  const fields = {};
  for (const [k, v] of Object.entries(obj)) {
    if (v !== undefined) fields[k] = toFsValue(v);
  }
  return fields;
}

export async function runFirestoreQuery(collectionId, whereFilter = null, idToken = null) {
  if (!isFirebaseConfigured()) return [];
  const baseUrl = getFirestoreBaseUrl();
  const structuredQuery = {
    from: [{ collectionId }]
  };
  if (whereFilter) {
    structuredQuery.where = {
      fieldFilter: {
        field: { fieldPath: whereFilter.field },
        op: 'EQUAL',
        value: toFsValue(whereFilter.value)
      }
    };
  }
  const headers = { 'Content-Type': 'application/json' };
  if (idToken) headers.Authorization = `Bearer ${idToken}`;

  const res = await fetch(`${baseUrl}:runQuery`, {
    method: 'POST',
    headers,
    body: JSON.stringify({ structuredQuery })
  });
  if (!res.ok) {
    const errText = await res.text();
    throw new Error(`Firestore query failed (${collectionId}): ${res.status} ${errText}`);
  }
  const rows = await res.json();
  return rows.map(r => docToObject(r.document)).filter(Boolean);
}

export async function checkIsCloudAdmin(session) {
  if (!session?.uid || !session?.idToken) return false;
  if (session.email && session.email.toLowerCase() === 'benjakusa@gmail.com') return true;
  try {
    const baseUrl = getFirestoreBaseUrl();
    const res = await fetch(`${baseUrl}/admins/${encodeURIComponent(session.uid)}`, {
      headers: { Authorization: `Bearer ${session.idToken}` }
    });
    return res.ok;
  } catch {
    return false;
  }
}

export async function commitFirestoreUpsert(collectionId, docId, payload, allowedUpdateFields, session) {
  if (!isFirebaseConfigured() || !session?.idToken || !session?.uid) return false;
  const active = await refreshCloudSession(session);
  if (!active?.idToken) throw new Error('Cloud session expired. Please reconnect.');

  const baseUrl = getFirestoreBaseUrl();
  const docName = getDocFullPath(collectionId, docId);

  // Check existence first so create uses createdAt+createdBy and update preserves immutable fields
  const getRes = await fetch(`${baseUrl}/${collectionId}/${encodeURIComponent(docId)}`, {
    headers: { Authorization: `Bearer ${active.idToken}` }
  });
  const exists = getRes.ok;

  const writes = [];
  if (!exists) {
    const createPayload = {
      ...payload,
      createdBy: active.uid
    };
    writes.push({
      update: {
        name: docName,
        fields: toFsFields(createPayload)
      },
      currentDocument: { exists: false },
      updateTransforms: [
        { fieldPath: 'createdAt', setToServerValue: 'REQUEST_TIME' },
        { fieldPath: 'updatedAt', setToServerValue: 'REQUEST_TIME' }
      ]
    });
  } else {
    const updatePayload = {};
    for (const key of allowedUpdateFields) {
      if (key in payload && payload[key] !== undefined) {
        updatePayload[key] = payload[key];
      }
    }
    const maskPaths = Object.keys(updatePayload);
    writes.push({
      update: {
        name: docName,
        fields: toFsFields(updatePayload)
      },
      updateMask: { fieldPaths: maskPaths },
      currentDocument: { exists: true },
      updateTransforms: [{ fieldPath: 'updatedAt', setToServerValue: 'REQUEST_TIME' }]
    });
  }

  const commitRes = await fetch(`${baseUrl}:commit`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${active.idToken}`
    },
    body: JSON.stringify({ writes })
  });
  if (!commitRes.ok) {
    const errText = await commitRes.text();
    throw new Error(`Firestore write failed (${collectionId}/${docId}): ${commitRes.status} ${errText}`);
  }
  return true;
}

export async function deleteFirestoreDoc(collectionId, docId, session) {
  if (!isFirebaseConfigured() || !session?.idToken) return false;
  const active = await refreshCloudSession(session);
  if (!active?.idToken) throw new Error('Cloud session expired. Please reconnect.');

  const baseUrl = getFirestoreBaseUrl();
  const res = await fetch(`${baseUrl}/${collectionId}/${encodeURIComponent(docId)}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${active.idToken}` }
  });
  if (!res.ok && res.status !== 404) {
    const errText = await res.text();
    throw new Error(`Firestore delete failed (${collectionId}/${docId}): ${res.status} ${errText}`);
  }
  return true;
}
