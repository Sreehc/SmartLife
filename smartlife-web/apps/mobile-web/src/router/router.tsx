import { createBrowserRouter, Navigate } from 'react-router-dom';
import { AfterSalePage } from '../routes/AfterSalePage';
import { CouponDetailPage } from '../routes/CouponDetailPage';
import { FlashSaleTaskPage } from '../routes/FlashSaleTaskPage';
import { LoginPage } from '../routes/LoginPage';
import { ContentDetailPage } from '../routes/ContentDetailPage';
import { ChatSessionPage } from '../routes/ChatSessionPage';
import { CreatorNetworkPage } from '../routes/CreatorNetworkPage';
import { CreatorProfilePage } from '../routes/CreatorProfilePage';
import { GuideDetailPage } from '../routes/GuideDetailPage';
import { HomePage } from '../routes/HomePage';
import { MapPlaceholderPage } from '../routes/MapPlaceholderPage';
import { MessageCenterPage } from '../routes/MessageCenterPage';
import { MerchantDetailPage } from '../routes/MerchantDetailPage';
import { MobileLayout } from '../routes/MobileLayout';
import { OrderDetailPage } from '../routes/OrderDetailPage';
import { OrderListPage } from '../routes/OrderListPage';
import { OrderPreviewPage } from '../routes/OrderPreviewPage';
import { ProfileCouponsPage } from '../routes/ProfileCouponsPage';
import { ProfileFavoritesPage } from '../routes/ProfileFavoritesPage';
import { ProfileGrowthPage } from '../routes/ProfileGrowthPage';
import { ProfileHomePage } from '../routes/ProfileHomePage';
import { ProfilePendingReviewsPage } from '../routes/ProfilePendingReviewsPage';
import { ProfileRecentBrowsePage } from '../routes/ProfileRecentBrowsePage';
import { PublishCenterPage } from '../routes/PublishCenterPage';
import { PublishEditorPage } from '../routes/PublishEditorPage';
import { RankingDetailPage } from '../routes/RankingDetailPage';
import { RankingsPage } from '../routes/RankingsPage';
import { RequireAuthPage } from '../routes/RequireAuthPage';
import { SearchPage } from '../routes/SearchPage';

export const router = createBrowserRouter([
  {
    path: '/login',
    element: <LoginPage />
  },
  {
    path: '/',
    element: <MobileLayout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: 'map', element: <MapPlaceholderPage /> },
      {
        path: 'publish',
        element: <RequireAuthPage><PublishCenterPage /></RequireAuthPage>
      },
      {
        path: 'publish/editor',
        element: <RequireAuthPage><PublishEditorPage /></RequireAuthPage>
      },
      {
        path: 'messages',
        element: <RequireAuthPage><MessageCenterPage /></RequireAuthPage>
      },
      {
        path: 'profile',
        element: (
          <RequireAuthPage>
            <ProfileHomePage />
          </RequireAuthPage>
        )
      },
      {
        path: 'profile/favorites',
        element: <RequireAuthPage><ProfileFavoritesPage /></RequireAuthPage>
      },
      {
        path: 'profile/recent-browse',
        element: <RequireAuthPage><ProfileRecentBrowsePage /></RequireAuthPage>
      },
      {
        path: 'profile/growth',
        element: <RequireAuthPage><ProfileGrowthPage /></RequireAuthPage>
      },
      {
        path: 'profile/pending-reviews',
        element: <RequireAuthPage><ProfilePendingReviewsPage /></RequireAuthPage>
      },
      {
        path: 'profile/coupons',
        element: <RequireAuthPage><ProfileCouponsPage /></RequireAuthPage>
      }
    ]
  },
  {
    path: '/search',
    element: <SearchPage />
  },
  {
    path: '/posts/:postId',
    element: <ContentDetailPage />
  },
  {
    path: '/guides/:postId',
    element: <GuideDetailPage />
  },
  {
    path: '/merchants/:merchantId',
    element: <MerchantDetailPage />
  },
  {
    path: '/coupons/:couponId',
    element: <CouponDetailPage />
  },
  {
    path: '/flash-sale/tasks/:taskNo',
    element: <RequireAuthPage><FlashSaleTaskPage /></RequireAuthPage>
  },
  {
    path: '/orders/preview',
    element: <RequireAuthPage><OrderPreviewPage /></RequireAuthPage>
  },
  {
    path: '/orders',
    element: <RequireAuthPage><OrderListPage /></RequireAuthPage>
  },
  {
    path: '/orders/:orderNo',
    element: <RequireAuthPage><OrderDetailPage /></RequireAuthPage>
  },
  {
    path: '/chat/sessions/:sessionId',
    element: <RequireAuthPage><ChatSessionPage /></RequireAuthPage>
  },
  {
    path: '/orders/:orderNo/after-sale',
    element: <RequireAuthPage><AfterSalePage /></RequireAuthPage>
  },
  {
    path: '/rankings',
    element: <RankingsPage />
  },
  {
    path: '/rankings/:boardId',
    element: <RankingDetailPage />
  },
  {
    path: '/creators/:userId',
    element: <CreatorProfilePage />
  },
  {
    path: '/creators/:userId/network',
    element: <CreatorNetworkPage />
  },
  {
    path: '*',
    element: <Navigate to="/" replace />
  }
]);
