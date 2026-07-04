import type { ReactElement } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';

export function RequireAuthPage({ children }: { children: ReactElement }) {
  const location = useLocation();
  const { authStatus } = useAuth();

  if (authStatus === 'restoring') {
    return <div />;
  }

  if (authStatus !== 'authenticated') {
    return <Navigate to={`/login?redirect=${encodeURIComponent(location.pathname)}`} replace />;
  }

  return children;
}
