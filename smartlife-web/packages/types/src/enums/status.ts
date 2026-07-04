export type OrderStatus =
  | 'PROCESSING'
  | 'PENDING_PAYMENT'
  | 'PAID'
  | 'CANCELLED'
  | 'VERIFIED'
  | 'REFUND_PENDING'
  | 'REFUNDED';

export type CouponStatus = 'NOT_STARTED' | 'ONGOING' | 'ENDED' | 'OFFLINE';

export type FlashSalePurchaseStatus = 'PROCESSING' | 'SUCCESS' | 'FAILED';

export type AfterSaleStatus = 'REFUND_PENDING' | 'REFUNDED';

export type ChatSessionStatus = 'OPEN' | 'CLOSED' | 'TRANSFERRED';

export type ContentType = 'NOTE' | 'SHORT_VIDEO' | 'GUIDE';

export type ContentStatus =
  | 'DRAFT'
  | 'PENDING_REVIEW'
  | 'PUBLISHED'
  | 'REJECTED'
  | 'OFFLINE';

export type RankingBoardType = 'CITY_POPULAR' | 'CITY_REPUTATION' | 'CATEGORY_TOP';

export type AuthStatus = 'anonymous' | 'restoring' | 'authenticated';

export type LocationStatus = 'idle' | 'locating' | 'success' | 'denied' | 'failed';

export type UserRole = 'USER' | 'MERCHANT' | 'ADMIN';
