import {
  type PropsWithChildren,
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState
} from 'react';
import { authApi, setAccessTokenResolver, setRequestTraceIdResolver, setUnauthorizedHandler } from '@smartlife/api';
import type {
  AuthLoginResponse,
  AuthStatus,
  CurrentUserSession,
  RefreshTokenResponse,
  UserProfile
} from '@smartlife/types';
import { readStorage, removeStorage, storageKeys, writeStorage } from '@smartlife/utils';

type AuthContextValue = {
  authStatus: AuthStatus;
  accessToken: string | null;
  refreshToken: string | null;
  currentUser: UserProfile | null;
  signIn: (payload: AuthLoginResponse) => void;
  refreshSession: () => Promise<string | null>;
  signOut: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: PropsWithChildren) {
  const [authStatus, setAuthStatus] = useState<AuthStatus>('restoring');
  const [accessToken, setAccessToken] = useState<string | null>(null);
  const [refreshToken, setRefreshToken] = useState<string | null>(null);
  const [currentUser, setCurrentUser] = useState<UserProfile | null>(null);

  useEffect(() => {
    setAccessTokenResolver(() => accessToken);
    setRequestTraceIdResolver(() => crypto.randomUUID());
  }, [accessToken]);

  useEffect(() => {
    setUnauthorizedHandler(async () => refreshSession());
    return () => setUnauthorizedHandler(undefined);
  });

  useEffect(() => {
    const storedAccessToken = window.localStorage.getItem(storageKeys.accessToken);
    const storedRefreshToken = window.localStorage.getItem(storageKeys.refreshToken);
    const storedUser = readStorage<UserProfile>(storageKeys.currentUser);

    if (storedAccessToken) {
      setAccessToken(storedAccessToken);
    }
    if (storedRefreshToken) {
      setRefreshToken(storedRefreshToken);
    }
    if (storedUser) {
      setCurrentUser(storedUser);
    }

    restoreSession(storedAccessToken, storedRefreshToken)
      .catch(() => clearSession())
      .finally(() => {
        setAuthStatus((current) => (current === 'restoring' ? 'anonymous' : current));
      });
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      authStatus,
      accessToken,
      refreshToken,
      currentUser,
      signIn: (payload) => {
        persistSession(payload.accessToken, payload.refreshToken, payload.user);
        setAuthStatus('authenticated');
      },
      refreshSession,
      signOut
    }),
    [accessToken, authStatus, currentUser, refreshToken]
  );

  async function restoreSession(storedAccessToken: string | null, storedRefreshToken: string | null) {
    if (!storedAccessToken && !storedRefreshToken) {
      clearSession();
      return;
    }

    if (storedAccessToken) {
      try {
        const profile = await authApi.getCurrentUser();
        persistSession(storedAccessToken, storedRefreshToken ?? '', profile);
        setAuthStatus('authenticated');
        return;
      } catch {
        // Fallback to refresh flow.
      }
    }

    if (storedRefreshToken) {
      const nextToken = await refreshSession(storedRefreshToken);
      if (!nextToken) {
        clearSession();
      }
    }
  }

  async function refreshSession(forcedRefreshToken = refreshToken): Promise<string | null> {
    if (!forcedRefreshToken) {
      clearSession();
      return null;
    }

    try {
      const nextTokens: RefreshTokenResponse = await authApi.refresh({
        refreshToken: forcedRefreshToken
      });
      const profile = await authApi.getCurrentUser();
      persistSession(nextTokens.accessToken, nextTokens.refreshToken, profile);
      setAuthStatus('authenticated');
      return nextTokens.accessToken;
    } catch {
      clearSession();
      return null;
    }
  }

  async function signOut() {
    try {
      await authApi.logout(refreshToken ?? undefined);
    } finally {
      clearSession();
    }
  }

  function persistSession(nextAccessToken: string, nextRefreshToken: string, user: UserProfile) {
    window.localStorage.setItem(storageKeys.accessToken, nextAccessToken);
    if (nextRefreshToken) {
      window.localStorage.setItem(storageKeys.refreshToken, nextRefreshToken);
    } else {
      window.localStorage.removeItem(storageKeys.refreshToken);
    }
    writeStorage(storageKeys.currentUser, user);
    setAccessToken(nextAccessToken);
    setRefreshToken(nextRefreshToken);
    setCurrentUser(user);
  }

  function clearSession() {
    removeStorage(storageKeys.currentUser);
    window.localStorage.removeItem(storageKeys.accessToken);
    window.localStorage.removeItem(storageKeys.refreshToken);
    setAccessToken(null);
    setRefreshToken(null);
    setCurrentUser(null);
    setAuthStatus('anonymous');
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
