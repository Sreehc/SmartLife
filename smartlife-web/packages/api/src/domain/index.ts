import type {
  AdminChatConfig,
  AdminChatConfigRequest,
  AdminConfigActionResponse,
  AdminCouponItem,
  AdminCouponStatusRequest,
  AdminGrowthConfig,
  AdminGrowthConfigRequest,
  AdminOperatorSession,
  AdminPostAuditRequest,
  AdminPostReviewItem,
  AdminRankingConfigItem,
  AdminRankingUpdateRequest,
  AdminReviewAuditItem,
  AdminUserItem,
  AuthLoginRequest,
  AuthLoginResponse,
  AuthSendCodeRequest,
  AuthSendCodeResponse,
  AfterSaleRequest,
  ChatReplyPayload,
  ChatSessionDetail,
  CheckinRequest,
  CreateChatSessionRequest,
  CityInfo,
  CouponInfo,
  CouponClaimResponse,
  CouponDetail,
  ContentFeedItem,
  ContentFeedParams,
  CreatorNetworkListItem,
  CreatorProfileDetail,
  DistrictInfo,
  FavoriteMerchantItem,
  FavoritePostItem,
  FlashSalePurchaseResponse,
  FlashSaleStockStatus,
  FlashSaleTaskResult,
  GrowthRecordItem,
  GuideDetail,
  HomeChannel,
  HomeFeedResult,
  MessageListItem,
  MapMerchantDrawer,
  MapPoiItem,
  MediaUploadResponse,
  MerchantAdminActionResponse,
  MerchantAdminCouponCreateRequest,
  MerchantAdminCouponItem,
  MerchantAdminPostItem,
  MerchantAdminReviewItem,
  MerchantVerifyRequest,
  MerchantVerifyRecordItem,
  MerchantVerifyResponse,
  MerchantDetail,
  MerchantSearchParams,
  MerchantSummary,
  OrderActionResponse,
  OrderCreateRequest,
  OrderDetail,
  ProfileDashboard,
  ProfileInsights,
  PlaceMarkRequest,
  OrderPreview,
  OrderPreviewRequest,
  OrderSummary,
  PostCommentItem,
  PostDetail,
  PostInteractionState,
  PostPublishRequest,
  PostPublishResult,
  RefreshTokenRequest,
  RefreshTokenResponse,
  RankingDetail,
  RankingListItem,
  SocialMessageSummary,
  UserGrowthInfo,
  UserReviewListItem,
  ReviewItem,
  SearchSuggestItem,
  MerchantReviewSummary,
  UserProfile
} from '@smartlife/types';
import { request } from '../client/http';

export const authApi = {
  sendCode: (payload: AuthSendCodeRequest) =>
    request<AuthSendCodeResponse>({
      url: '/auth/send-code',
      method: 'POST',
      data: payload
    }),
  login: (payload: AuthLoginRequest) =>
    request<AuthLoginResponse>({
      url: '/auth/login',
      method: 'POST',
      data: payload
    }),
  refresh: (payload: RefreshTokenRequest) =>
    request<RefreshTokenResponse>({
      url: '/auth/refresh',
      method: 'POST',
      data: payload
    }),
  logout: (refreshToken?: string) =>
    request<void>({
      url: '/auth/logout',
      method: 'POST',
      data: refreshToken ? { refreshToken } : undefined
    }),
  getCurrentUser: () =>
    request<UserProfile>({
      url: '/users/me',
      method: 'GET'
    })
};

export const cityApi = {
  getHotCities: () =>
    request<CityInfo[]>({
      url: '/cities/hot',
      method: 'GET'
    }),
  getDistrictsByCity: (cityId: number) =>
    request<DistrictInfo[]>({
      url: `/cities/${cityId}/districts`,
      method: 'GET'
    }),
  getCurrentCity: (lat: number, lng: number) =>
    request<CityInfo>({
      url: '/cities/current',
      method: 'GET',
      params: { lat, lng }
    })
};

export const homeApi = {
  getChannels: (activeKey = 'city') =>
    request<HomeChannel[]>({
      url: '/home/channels',
      method: 'GET',
      params: { activeKey }
    }),
  getFeed: (params: { cityId: number; pageNo?: number; pageSize?: number }) =>
    request<HomeFeedResult>({
      url: '/home/feed',
      method: 'GET',
      params
    })
};

export const mapApi = {
  getPois: (params: { cityId: number; lat?: number; lng?: number; category?: string }) =>
    request<MapPoiItem[]>({
      url: '/map/pois',
      method: 'GET',
      params
    }),
  getPoiDrawer: (merchantId: number) =>
    request<MapMerchantDrawer>({
      url: `/map/pois/${merchantId}/drawer`,
      method: 'GET'
    })
};

export const searchApi = {
  getSuggestions: (keyword: string) =>
    request<SearchSuggestItem[]>({
      url: '/search/suggest',
      method: 'GET',
      params: { keyword }
    })
};

export const merchantApi = {
  search: (params: MerchantSearchParams) =>
    request<MerchantSummary[]>({
      url: '/merchants',
      method: 'GET',
      params
    }),
  getDetail: (merchantId: number) =>
    request<MerchantDetail>({
      url: `/merchants/${merchantId}`,
      method: 'GET'
    }),
  getReviewSummary: (merchantId: number) =>
    request<MerchantReviewSummary>({
      url: `/merchants/${merchantId}/review-summary`,
      method: 'GET'
    }),
  getReviews: (merchantId: number) =>
    request<ReviewItem[]>({
      url: `/merchants/${merchantId}/reviews`,
      method: 'GET'
    }),
  getCoupons: (merchantId: number) =>
    request<CouponInfo[]>({
      url: `/merchants/${merchantId}/coupons`,
      method: 'GET'
    })
};

export const couponApi = {
  getDetail: (couponId: number) =>
    request<CouponDetail>({
      url: `/coupons/${couponId}`,
      method: 'GET'
    }),
  claim: (couponId: number) =>
    request<CouponClaimResponse>({
      url: `/coupons/${couponId}/claim`,
      method: 'POST'
    })
};

export const flashSaleApi = {
  getStock: (couponId: number) =>
    request<FlashSaleStockStatus>({
      url: `/flash-sale/${couponId}/stock`,
      method: 'GET'
    }),
  purchase: (couponId: number) =>
    request<FlashSalePurchaseResponse>({
      url: `/flash-sale/${couponId}/purchase`,
      method: 'POST'
    }),
  getTaskResult: (taskNo: string) =>
    request<FlashSaleTaskResult>({
      url: `/flash-sale/purchases/${taskNo}`,
      method: 'GET'
    })
};

export const contentApi = {
  getFeed: (params: ContentFeedParams) =>
    request<ContentFeedItem[]>({
      url: '/content/feed',
      method: 'GET',
      params
    }),
  getPostDetail: (postId: number) =>
    request<PostDetail>({
      url: `/posts/${postId}`,
      method: 'GET'
    }),
  getGuideDetail: (postId: number) =>
    request<GuideDetail>({
      url: `/guides/${postId}`,
      method: 'GET'
    }),
  createPost: (payload: PostPublishRequest) =>
    request<PostPublishResult>({
      url: '/posts',
      method: 'POST',
      data: payload
    }),
  updatePost: (postId: number, payload: PostPublishRequest) =>
    request<PostPublishResult>({
      url: `/posts/${postId}`,
      method: 'PUT',
      data: payload
    }),
  likePost: (postId: number) =>
    request<PostInteractionState>({
      url: `/posts/${postId}/like`,
      method: 'POST'
    }),
  favoritePost: (postId: number) =>
    request<PostInteractionState>({
      url: `/posts/${postId}/favorite`,
      method: 'POST'
    }),
  commentPost: (postId: number, content: string) =>
    request<PostCommentItem>({
      url: `/posts/${postId}/comments`,
      method: 'POST',
      data: { content }
    }),
  checkin: (payload: CheckinRequest) =>
    request<PostPublishResult>({
      url: '/checkins',
      method: 'POST',
      data: payload
    }),
  markPlace: (payload: PlaceMarkRequest) =>
    request<PostPublishResult>({
      url: '/places/mark',
      method: 'POST',
      data: payload
    })
};

export const uploadApi = {
  uploadPostMedia: async (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return request<MediaUploadResponse>({
      url: '/media/upload',
      method: 'POST',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  }
};

export const creatorApi = {
  follow: (userId: number) =>
    request<{ following: boolean }>({
      url: `/creators/${userId}/follow`,
      method: 'POST'
    }),
  getProfile: (userId: number) =>
    request<CreatorProfileDetail>({
      url: `/creators/${userId}`,
      method: 'GET'
    }),
  getFollows: (userId: number) =>
    request<CreatorNetworkListItem[]>({
      url: `/creators/${userId}/follows`,
      method: 'GET'
    }),
  getFans: (userId: number) =>
    request<CreatorNetworkListItem[]>({
      url: `/creators/${userId}/fans`,
      method: 'GET'
    })
};

export const rankingApi = {
  list: (params?: { cityId?: number; boardType?: string }) =>
    request<RankingListItem[]>({
      url: '/rankings',
      method: 'GET',
      params
    }),
  detail: (boardId: number) =>
    request<RankingDetail>({
      url: `/rankings/${boardId}`,
      method: 'GET'
    })
};

export const orderApi = {
  preview: (payload: OrderPreviewRequest) =>
    request<OrderPreview>({
      url: '/orders/preview',
      method: 'POST',
      data: payload
    }),
  create: (payload: OrderCreateRequest) =>
    request<OrderActionResponse>({
      url: '/orders',
      method: 'POST',
      data: payload
    }),
  pay: (orderNo: string) =>
    request<OrderActionResponse>({
      url: `/orders/${orderNo}/pay`,
      method: 'POST'
    }),
  cancel: (orderNo: string) =>
    request<OrderActionResponse>({
      url: `/orders/${orderNo}/cancel`,
      method: 'POST'
    }),
  afterSale: (orderNo: string, payload: AfterSaleRequest) =>
    request<OrderActionResponse>({
      url: `/orders/${orderNo}/after-sale`,
      method: 'POST',
      data: payload
    }),
  list: (status?: string) =>
    request<OrderSummary[]>({
      url: '/orders',
      method: 'GET',
      params: status ? { status } : undefined
    }),
  detail: (orderNo: string) =>
    request<OrderDetail>({
      url: `/orders/${orderNo}`,
      method: 'GET'
    })
};
export const messageApi = {
  getSocialSummary: () =>
    request<SocialMessageSummary>({
      url: '/messages/social-summary',
      method: 'GET'
    }),
  list: (params: { category: string; subType?: string; pageNo?: number; pageSize?: number }) =>
    request<MessageListItem[]>({
      url: '/messages',
      method: 'GET',
      params
    }),
  markRead: (messageId: string) =>
    request<{ messageId: number; read: boolean }>({
      url: `/messages/${messageId}/read`,
      method: 'POST'
    }),
  markCategoryRead: (category: string) =>
    request<void>({
      url: '/messages/read',
      method: 'POST',
      params: { category }
    })
};

export const favoriteApi = {
  getMerchantFavorites: () =>
    request<FavoriteMerchantItem[]>({
      url: '/favorites/merchants',
      method: 'GET'
    }),
  getPostFavorites: () =>
    request<FavoritePostItem[]>({
      url: '/favorites/posts',
      method: 'GET'
    })
};

export const profileApi = {
  getDashboard: () =>
    request<ProfileDashboard>({
      url: '/users/me/dashboard',
      method: 'GET'
    }),
  getInsights: () =>
    request<ProfileInsights>({
      url: '/users/me/profile-insights',
      method: 'GET'
    }),
  getGrowth: () =>
    request<UserGrowthInfo>({
      url: '/users/me/growth',
      method: 'GET'
    }),
  getMyReviews: () =>
    request<UserReviewListItem[]>({
      url: '/users/me/reviews',
      method: 'GET'
    })
};

export const chatApi = {
  createSession: (payload?: CreateChatSessionRequest) =>
    request<ChatSessionDetail>({
      url: '/chat/sessions',
      method: 'POST',
      data: payload
    }),
  getMessages: (sessionId: number) =>
    request<ChatSessionDetail>({
      url: `/chat/sessions/${sessionId}/messages`,
      method: 'GET'
    }),
  sendMessage: (sessionId: number, content: string) =>
    request<ChatReplyPayload>({
      url: `/chat/sessions/${sessionId}/messages`,
      method: 'POST',
      data: { content }
    }),
  transfer: (sessionId: number, reason?: string) =>
    request<ChatSessionDetail>({
      url: `/chat/sessions/${sessionId}/transfer`,
      method: 'POST',
      data: reason ? { reason } : undefined
    }),
  closeSession: (sessionId: number, reason?: string) =>
    request<ChatSessionDetail>({
      url: `/chat/sessions/${sessionId}/close`,
      method: 'POST',
      data: reason ? { reason } : undefined
    })
};
export const adminApi = {
  sendCode: (payload: AuthSendCodeRequest) =>
    request<AuthSendCodeResponse>({
      url: '/admin/auth/send-code',
      method: 'POST',
      data: payload
    }),
  login: (payload: AuthLoginRequest) =>
    request<AdminOperatorSession>({
      url: '/admin/auth/login',
      method: 'POST',
      data: payload
    }),
  listUsers: () =>
    request<AdminUserItem[]>({
      url: '/admin/users',
      method: 'GET'
    }),
  listCoupons: () =>
    request<AdminCouponItem[]>({
      url: '/admin/coupons',
      method: 'GET'
    }),
  updateCouponStatus: (couponId: number, payload: AdminCouponStatusRequest) =>
    request<AdminConfigActionResponse>({
      url: `/admin/coupons/${couponId}/status`,
      method: 'POST',
      data: payload
    }),
  listReviews: () =>
    request<AdminReviewAuditItem[]>({
      url: '/admin/reviews',
      method: 'GET'
    }),
  auditReview: (reviewId: number, payload: AdminPostAuditRequest) =>
    request<AdminConfigActionResponse>({
      url: `/admin/reviews/${reviewId}/audit`,
      method: 'POST',
      data: payload
    }),
  listPosts: () =>
    request<AdminPostReviewItem[]>({
      url: '/admin/posts',
      method: 'GET'
    }),
  auditPost: (postId: number, payload: AdminPostAuditRequest) =>
    request<AdminConfigActionResponse>({
      url: `/admin/posts/${postId}/audit`,
      method: 'POST',
      data: payload
    }),
  listRankings: () =>
    request<AdminRankingConfigItem[]>({
      url: '/admin/rankings',
      method: 'GET'
    }),
  updateRanking: (boardId: number, payload: AdminRankingUpdateRequest) =>
    request<AdminConfigActionResponse>({
      url: `/admin/rankings/${boardId}`,
      method: 'PUT',
      data: payload
    }),
  getGrowthConfig: () =>
    request<AdminGrowthConfig>({
      url: '/admin/growth/config',
      method: 'GET'
    }),
  updateGrowthConfig: (payload: AdminGrowthConfigRequest) =>
    request<AdminGrowthConfig>({
      url: '/admin/growth/config',
      method: 'PUT',
      data: payload
    }),
  getChatConfig: () =>
    request<AdminChatConfig>({
      url: '/admin/chat/config',
      method: 'GET'
    }),
  updateChatConfig: (payload: AdminChatConfigRequest) =>
    request<AdminChatConfig>({
      url: '/admin/chat/config',
      method: 'PUT',
      data: payload
    })
};

export const merchantAdminApi = {
  sendCode: (payload: AuthSendCodeRequest) =>
    request<AuthSendCodeResponse>({
      url: '/merchant-admin/auth/send-code',
      method: 'POST',
      data: payload
    }),
  login: (payload: AuthLoginRequest) =>
    request<AuthLoginResponse>({
      url: '/merchant-admin/auth/login',
      method: 'POST',
      data: payload
    }),
  listCoupons: () =>
    request<MerchantAdminCouponItem[]>({
      url: '/merchant-admin/coupons',
      method: 'GET'
    }),
  createCoupon: (payload: MerchantAdminCouponCreateRequest) =>
    request<MerchantAdminActionResponse>({
      url: '/merchant-admin/coupons',
      method: 'POST',
      data: payload
    }),
  updateCouponStatus: (couponId: number, status: string) =>
    request<MerchantAdminActionResponse>({
      url: `/merchant-admin/coupons/${couponId}/status`,
      method: 'POST',
      params: { status }
    }),
  listReviews: () =>
    request<MerchantAdminReviewItem[]>({
      url: '/merchant-admin/reviews',
      method: 'GET'
    }),
  listPosts: () =>
    request<MerchantAdminPostItem[]>({
      url: '/merchant-admin/posts',
      method: 'GET'
    }),
  listVerifyRecords: () =>
    request<MerchantVerifyRecordItem[]>({
      url: '/merchant-admin/verify-records',
      method: 'GET'
    }),
  verifyOrder: (payload: MerchantVerifyRequest) =>
    request<MerchantVerifyResponse>({
      url: '/merchant-admin/orders/verify',
      method: 'POST',
      data: payload
    })
};
