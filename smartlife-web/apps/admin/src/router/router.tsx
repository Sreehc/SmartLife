import { createBrowserRouter } from 'react-router-dom';
import { AdminHomePage } from '../routes/AdminHomePage';
import { AdminLoginPage } from '../routes/AdminLoginPage';

export const router = createBrowserRouter([
  {
    path: '/login',
    element: <AdminLoginPage />
  },
  {
    path: '/',
    element: <AdminHomePage />
  }
]);
