import { PropsWithChildren, createContext, useContext, useEffect, useMemo, useState } from 'react';
import { setAccessTokenResolver, setUnauthorizedHandler } from '@smartlife/api';
import type { AuthLoginResponse } from '@smartlife/types';
import { removeStorage, storageKeys, writeStorage } from '@smartlife/utils';

type AdminAuthContextValue = {
  accessToken: string | null;
  isAuthenticated: boolean;
  signIn: (payload: AuthLoginResponse) => void;
  signOut: () => void;
};

const AdminAuthContext = createContext<AdminAuthContextValue | null>(null);

export function AdminAuthProvider({ children }: PropsWithChildren) {
  const [accessToken, setAccessToken] = useState<string | null>(
    window.localStorage.getItem(storageKeys.accessToken)
  );

  useEffect(() => {
    setAccessTokenResolver(() => accessToken);
    setUnauthorizedHandler(async () => null);
  }, [accessToken]);

  const value = useMemo<AdminAuthContextValue>(
    () => ({
      accessToken,
      isAuthenticated: Boolean(accessToken),
      signIn: (payload) => {
        window.localStorage.setItem(storageKeys.accessToken, payload.accessToken);
        window.localStorage.setItem(storageKeys.refreshToken, payload.refreshToken);
        writeStorage(storageKeys.currentUser, payload.user);
        setAccessToken(payload.accessToken);
      },
      signOut: () => {
        window.localStorage.removeItem(storageKeys.accessToken);
        window.localStorage.removeItem(storageKeys.refreshToken);
        removeStorage(storageKeys.currentUser);
        setAccessToken(null);
      }
    }),
    [accessToken]
  );

  return <AdminAuthContext.Provider value={value}>{children}</AdminAuthContext.Provider>;
}

export function useAdminAuth() {
  const context = useContext(AdminAuthContext);
  if (!context) {
    throw new Error('useAdminAuth must be used within AdminAuthProvider');
  }
  return context;
}
