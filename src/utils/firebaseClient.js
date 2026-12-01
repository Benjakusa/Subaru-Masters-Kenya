import { getApp, getApps, initializeApp } from 'firebase/app';
import { getAnalytics, isSupported as isAnalyticsSupported } from 'firebase/analytics';
import {
  getAuth,
  getRedirectResult,
  GoogleAuthProvider,
  signInWithEmailAndPassword,
  signInWithPopup,
  signInWithRedirect,
  signOut
} from 'firebase/auth';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  getFirestore,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where
} from 'firebase/firestore';

const DEFAULT_FIREBASE_CONFIG = {
  apiKey: 'AIzaSyD3Xo3tW7Pzjg3bJg1HZmd3JuSpkse6how',
  authDomain: 'subaru-89df4.firebaseapp.com',
  projectId: 'subaru-89df4',
  storageBucket: 'subaru-89df4.firebasestorage.app',
  messagingSenderId: '1045354796445',
  appId: '1:1045354796445:web:ce8001498671d144f1cb74',
  measurementId: 'G-630ZXYQMJ2'
};

const DEFAULT_DATABASE_ID = '(default)';
const CLOUD_AUTH_STORAGE_KEY = 'smk_firebase_auth_v1';

function envOrDefault(key, fallback) {
  const val = import.meta.env[key];
  return typeof val === 'string' && val.trim() ? val.trim() : fallback;
}

export function getFirebaseConfig() {
  return {
    apiKey: envOrDefault('VITE_FIREBASE_API_KEY', DEFAULT_FIREBASE_CONFIG.apiKey),
    authDomain: envOrDefault('VITE_FIREBASE_AUTH_DOMAIN', DEFAULT_FIREBASE_CONFIG.authDomain),
    projectId: envOrDefault('VITE_FIREBASE_PROJECT_ID', DEFAULT_FIREBASE_CONFIG.projectId),
    storageBucket: envOrDefault('VITE_FIREBASE_STORAGE_BUCKET', DEFAULT_FIREBASE_CONFIG.storageBucket),
    messagingSenderId: envOrDefault('VITE_FIREBASE_MESSAGING_SENDER_ID', DEFAULT_FIREBASE_CONFIG.messagingSenderId),
    appId: envOrDefault('VITE_FIREBASE_APP_ID', DEFAULT_FIREBASE_CONFIG.appId),
    measurementId: envOrDefault('VITE_FIREBASE_MEASUREMENT_ID', DEFAULT_FIREBASE_CONFIG.measurementId),
    databaseId: envOrDefault('VITE_FIREBASE_DATABASE_ID', DEFAULT_DATABASE_ID)
  };
}

export function isFirebaseConfigured() {
  const cfg = getFirebaseConfig();
  return Boolean(cfg.apiKey && cfg.projectId && cfg.appId);
}

const resolvedConfig = getFirebaseConfig();
const sdkConfig = {
  apiKey: resolvedConfig.apiKey,
  authDomain: resolvedConfig.authDomain,
  projectId: resolvedConfig.projectId,
  storageBucket: resolvedConfig.storageBucket,
  messagingSenderId: resolvedConfig.messagingSenderId,
  appId: resolvedConfig.appId,
  measurementId: resolvedConfig.measurementId
};

export const app = getApps().length ? getApp() : initializeApp(sdkConfig);
export const auth = getAuth(app);
export const db =
  resolvedConfig.databaseId && resolvedConfig.databaseId !== '(default)'
    ? getFirestore(app, resolvedConfig.databaseId)
    : getFirestore(app);

export let analytics = null;
if (typeof window !== 'undefined' && sdkConfig.measurementId) {
  isAnalyticsSupported()
    .then(supported => {
      if (supported) {
        analytics = getAnalytics(app);
      }
    })
    .catch(() => {
      // Analytics unsupported (e.g., restricted browser environment)
    });
}

export function loadStoredCloudAuth() {
  try {
    const raw = localStorage.getItem(CLOUD_AUTH_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed && parsed.uid) return parsed;
  } catch {
    // ignore storage errors
  }
  return null;
}

export function saveStoredCloudAuth(session) {
  try {
    if (!session) {
      localStorage.removeItem(CLOUD_AUTH_STORAGE_KEY);
      if (auth.currentUser) {
        signOut(auth).catch(() => {});
      }
    } else {
      localStorage.setItem(CLOUD_AUTH_STORAGE_KEY, JSON.stringify(session));
    }
  } catch {
    // ignore storage errors
  }
}

async function userToSession(user) {
  if (!user) return null;
  const idToken = await user.getIdToken();
  return {
    uid: user.uid,
    email: user.email || '',
    emailVerified: Boolean(user.emailVerified),
    idToken
  };
}

export async function refreshCloudSession() {
  await auth.authStateReady();
  const user = auth.currentUser;
  if (!user) {
    try {
      localStorage.removeItem(CLOUD_AUTH_STORAGE_KEY);
    } catch {
      // ignore storage errors
    }
    return null;
  }
  const session = await userToSession(user);
  saveStoredCloudAuth(session);
  return session;
}

function formatAuthError(err) {
  const code = err?.code || '';
  if (code === 'auth/unauthorized-domain') {
    return new Error('Sign-in is not authorized for this domain.');
  }
  if (code === 'auth/configuration-not-found') {
    return new Error('Cloud sign-in is not enabled yet.');
  }
  if (
    code === 'auth/invalid-credential' ||
    code === 'auth/wrong-password' ||
    code === 'auth/user-not-found' ||
    code === 'auth/invalid-email'
  ) {
    return new Error('Invalid sign-in credentials.');
  }
  if (code === 'auth/popup-closed-by-user') {
    return new Error('Sign-in was cancelled.');
  }
  if (code === 'auth/network-request-failed') {
    return new Error('Network error. Please check your connection.');
  }
  return new Error('Unable to sign in. Please try again.');
}

export async function signInWithFirebaseEmail(email, password) {
  if (!isFirebaseConfigured()) throw new Error('Cloud sync is not configured.');
  try {
    const credential = await signInWithEmailAndPassword(auth, email, password);
    const session = await userToSession(credential.user);
    saveStoredCloudAuth(session);
    return session;
  } catch (err) {
    throw formatAuthError(err);
  }
}

export async function signInWithGooglePopup() {
  if (!isFirebaseConfigured()) throw new Error('Cloud sync is not configured.');
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  try {
    const credential = await signInWithPopup(auth, provider);
    const session = await userToSession(credential.user);
    saveStoredCloudAuth(session);
    return session;
  } catch (err) {
    const code = err?.code || '';
    if (code === 'auth/popup-blocked' || code === 'auth/cancelled-popup-request') {
      await signInWithRedirect(auth, provider);
      return { redirecting: true };
    }
    throw formatAuthError(err);
  }
}

export async function completeGoogleRedirectSignIn() {
  if (!isFirebaseConfigured()) return null;
  try {
    const result = await getRedirectResult(auth);
    if (!result?.user) return null;
    const session = await userToSession(result.user);
    saveStoredCloudAuth(session);
    return session;
  } catch {
    return null;
  }
}

function serializeFirestoreValue(val) {
  if (val === null || val === undefined) return val;
  if (typeof val === 'object' && typeof val.toDate === 'function') {
    return val.toDate().toISOString();
  }
  if (Array.isArray(val)) {
    return val.map(serializeFirestoreValue);
  }
  if (typeof val === 'object') {
    const out = {};
    for (const [k, v] of Object.entries(val)) {
      if (v !== undefined) out[k] = serializeFirestoreValue(v);
    }
    return out;
  }
  return val;
}

export async function runFirestoreQuery(collectionId, whereFilter = null) {
  if (!isFirebaseConfigured()) return [];
  const colRef = collection(db, collectionId);
  const q = whereFilter
    ? query(colRef, where(whereFilter.field, '==', whereFilter.value))
    : colRef;
  const snap = await getDocs(q);
  return snap.docs.map(d => ({
    id: d.id,
    ...serializeFirestoreValue(d.data())
  }));
}

export async function checkIsCloudAdmin(session) {
  await auth.authStateReady();
  const currentUser = auth.currentUser;
  const uid = currentUser?.uid || session?.uid;
  const email = currentUser?.email || session?.email || '';
  const emailVerified = currentUser ? currentUser.emailVerified : session?.emailVerified !== false;

  if (!uid) return false;
  if (email.toLowerCase() === 'twinsistersgraphics@gmail.com' && emailVerified) {
    return true;
  }
  try {
    const adminSnap = await getDoc(doc(db, 'admins', uid));
    return adminSnap.exists();
  } catch {
    return false;
  }
}

export async function commitFirestoreUpsert(collectionId, docId, payload, allowedUpdateFields) {
  if (!isFirebaseConfigured()) return false;
  await auth.authStateReady();
  const user = auth.currentUser;
  if (!user) throw new Error('Cloud session expired. Please reconnect.');

  const docRef = doc(db, collectionId, docId);
  let exists = false;
  try {
    const existingSnap = await getDoc(docRef);
    exists = existingSnap.exists();
  } catch {
    exists = false;
  }

  if (!exists) {
    await setDoc(docRef, {
      ...payload,
      createdBy: user.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  } else {
    const updatePayload = {};
    for (const key of allowedUpdateFields) {
      if (key in payload && payload[key] !== undefined) {
        updatePayload[key] = payload[key];
      }
    }
    updatePayload.updatedAt = serverTimestamp();
    await updateDoc(docRef, updatePayload);
  }
  return true;
}

export async function deleteFirestoreDoc(collectionId, docId) {
  if (!isFirebaseConfigured()) return false;
  await auth.authStateReady();
  if (!auth.currentUser) throw new Error('Cloud session expired. Please reconnect.');
  await deleteDoc(doc(db, collectionId, docId));
  return true;
}
