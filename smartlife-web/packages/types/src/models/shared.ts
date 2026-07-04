import type { ChatSessionStatus, ContentStatus, ContentType } from '../enums/status';

export interface UserProfile {
  id: number;
  nickname: string;
  avatar: string;
  mobileMasked?: string | null;
  emailMasked?: string | null;
  defaultCity: CityInfo | null;
}

export interface CityInfo {
  id: number;
  name: string;
  code: string;
  isHot: boolean;
}

export interface DistrictInfo {
  id: number;
  cityId: number;
  name: string;
}

export interface AuthSendCodeRequest {
  email: string;
}

export interface AuthLoginRequest {
  email: string;
  code: string;
}

export interface AuthSendCodeResponse {
  sent: boolean;
  debugCode?: string | null;
}

export interface AuthLoginResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  user: UserProfile;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface RefreshTokenResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}

export interface CurrentUserSession {
  accessToken: string;
  refreshToken: string;
  user: UserProfile;
}

export interface CouponInfo {
  id: number;
  merchantId?: number;
  title: string;
  couponType: string;
  originPrice: number;
  salePrice: number;
  startTime: string;
  endTime: string;
  status: string;
  availableStock: number;
}

export interface ReviewItem {
  id: number;
  userNickname: string;
  score: number;
  content: string;
  images: string[];
  createdAt: string;
}

export interface MerchantSummary {
  id: number;
  name: string;
  cover: string;
  rating: number;
  saleCount: number;
  avgPrice: number;
  distanceText: string;
  tags: string[];
  couponBrief: string;
}

export interface MerchantDetail {
  id: number;
  name: string;
  images: string[];
  rating: number;
  saleCount: number;
  avgPrice: number;
  distanceText: string;
  businessStatus: string;
  address: string;
  tags: string[];
  couponList: CouponInfo[];
  reviewSummary: MerchantReviewSummary;
  relatedContents: ContentSummary[];
  reviews: ReviewItem[];
  similarMerchants: MerchantSummary[];
  rankings: RankingCardSummary[];
}

export interface FlashSaleStockStatus {
  couponId: number;
  status: string;
  availableStock: number;
  userPurchased: boolean;
}

export interface CouponClaimResponse {
  claimId: number;
  couponId: number;
  status: string;
  message: string;
}

export interface CouponDetail extends CouponInfo {
  merchantId: number;
  limitPerUser: number;
  description: string;
  totalStock: number;
  soldStock: number;
}

export interface FlashSalePurchaseResponse {
  taskNo: string;
  purchaseStatus: 'PROCESSING' | 'SUCCESS' | 'FAILED';
  message: string;
}

export interface FlashSaleTaskResult {
  taskNo: string;
  purchaseStatus: 'PROCESSING' | 'SUCCESS' | 'FAILED';
  message: string;
  orderNo: string | null;
}

export interface OrderPreview {
  sourceType: string;
  claimId: number | null;
  taskNo: string | null;
  existingOrderNo: string | null;
  merchant: MerchantSummary;
  coupon: CouponInfo;
  payAmount: number;
  notice: string;
}

export interface OrderPreviewRequest {
  claimId?: number;
  taskNo?: string;
}

export interface OrderCreateRequest {
  claimId: number;
}

export interface OrderActionResponse {
  orderNo: string;
  status: string;
  message: string;
}

export interface OrderDetail {
  orderId: number;
  orderNo: string;
  status: string;
  sourceType: string;
  merchant: MerchantSummary;
  coupon: CouponInfo;
  payAmount: number;
  verifyCode: string;
  payTime: string | null;
  verifiedAt: string | null;
  afterSaleStatus: string | null;
  afterSaleReason: string | null;
}

export interface OrderSummary {
  orderNo: string;
  status: string;
  sourceType: string;
  merchant: MerchantSummary;
  coupon: CouponInfo;
  payAmount: number;
  verifyCode: string | null;
  payTime: string | null;
}

export interface AfterSaleRequest {
  reason: string;
}

export interface MerchantVerifyRequest {
  verifyCode: string;
}

export interface MerchantVerifyResponse {
  verifyCode: string;
  orderNo: string;
  status: string;
  message: string;
}

export interface MerchantOperatorSession extends CurrentUserSession {}

export interface AdminOperatorSession extends AuthLoginResponse {}

export interface ChatSession {
  id: number;
  status: string;
  merchantId: number | null;
  orderId: string | null;
}

export interface ChatMessage {
  id: number;
  senderType: string;
  messageType: string;
  content: string;
  createdAt: string;
}

export interface ChatSessionContext {
  merchantId: number | null;
  merchantName: string | null;
  orderId: number | null;
  orderNo: string | null;
  sourcePage: string | null;
}

export type ChatMessageSenderType = 'USER' | 'AI' | 'SYSTEM';

export type ChatMessageType = 'TEXT' | 'TEXT_WITH_CARD';

export type ChatTransferStatus = 'NONE' | 'PENDING';

export type ToolFailureCode = 'FAQ_FALLBACK' | 'OUT_OF_SCOPE' | 'SYSTEM_ERROR';

export interface ChatStructuredCard {
  cardType: 'COUPON' | 'ORDER_STATUS' | 'MERCHANT' | 'CONTENT' | 'RANKING' | string;
  payload: Record<string, unknown>;
}

export interface ChatMessageItem {
  id: number;
  senderType: ChatMessageSenderType;
  messageType: ChatMessageType;
  content: string;
  cards: ChatStructuredCard[];
  toolName?: string | null;
  replyStatus?: string | null;
  createdAt: string;
}

export interface ChatReplyPayload {
  message: ChatMessageItem;
  fallbackUsed: boolean;
  fallbackReason?: string | null;
}

export interface ChatSessionDetail {
  sessionId: number;
  status: ChatSessionStatus;
  context: ChatSessionContext;
  messages: ChatMessageItem[];
  transferStatus: ChatTransferStatus;
  closedAt?: string | null;
}

export interface CreateChatSessionRequest {
  merchantId?: number;
  orderId?: number;
  sourcePage?: string;
  initialQuestion?: string;
}

export interface BadgeInfo {
  id: number;
  name: string;
  badgeType: string;
  description: string;
}

export interface PostAuthorSummary {
  id: number;
  nickname: string;
  avatar: string;
  bio?: string | null;
  level?: number | null;
  growthValue?: number | null;
  badges?: BadgeInfo[];
  fansCount?: number | null;
  followCount?: number | null;
}

export interface PostInteractionState {
  liked: boolean;
  favorited: boolean;
  followedAuthor: boolean;
}

export interface RelatedMerchantSummary {
  id: number;
  name: string | null;
}

export interface PostMediaItem {
  mediaType: 'IMAGE' | 'VIDEO';
  mediaUrl: string;
  coverUrl?: string | null;
}

export interface PostCommentItem {
  id: number;
  userId: number;
  userNickname: string;
  userAvatar: string;
  content: string;
  createdAt: string;
}

export interface PostSummary {
  id: number;
  postType: ContentType;
  title: string;
  cover: string;
  author: PostAuthorSummary;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  relatedMerchant: RelatedMerchantSummary | null;
  interaction: PostInteractionState;
}

export interface ContentSummary {
  id: number;
  postType: ContentType;
  title: string;
  cover: string;
  authorId: number;
  authorName: string;
  authorAvatar: string;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  merchantId: number | null;
  merchantName: string | null;
}

export interface ContentFeedItem extends PostSummary {}

export interface ContentFeedParams {
  cityId?: number;
  districtId?: number;
  authorId?: number;
  postType?: ContentType;
  pageNo?: number;
  pageSize?: number;
}

export interface PostDetail {
  id: number;
  postType: ContentType;
  title: string;
  content: string;
  mediaList: PostMediaItem[];
  author: PostAuthorSummary;
  topics: string[];
  relatedMerchants: RelatedMerchantSummary[];
  interaction: PostInteractionState;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  publishedAt: string;
  comments: PostCommentItem[];
  relatedContents: ContentFeedItem[];
}

export interface GuideDetail extends PostDetail {
  sceneTags: string[];
  recommendedReason: string;
  merchantList: RelatedMerchantSummary[];
  rankingRefs: RankingCardSummary[];
}

export interface CreatorProfile {
  userId: number;
  nickname: string;
  avatar: string;
  bio: string;
  level: number;
  growthValue: number;
  badges: BadgeInfo[];
  fansCount: number;
  followCount: number;
}

export interface CreatorProfileDetail extends CreatorProfile {
  backgroundImage?: string | null;
  likeReceivedCount: number;
  tasteProfileSummary?: string | null;
  featuredPosts: ContentFeedItem[];
  guideCollections: ContentFeedItem[];
  rankingRecords: RankingCardSummary[];
  isFollowing: boolean;
}

export interface CreatorListItem {
  userId: number;
  nickname: string;
  avatar: string;
  bio: string;
  level: number;
  fansCount: number;
  followCount: number;
  isFollowing: boolean;
}

export interface CreatorNetworkListItem extends CreatorListItem {}

export interface RankingBoard {
  id: number;
  boardType: string;
  title: string;
  city: CityInfo | null;
  category: string;
  summary: string;
}

export interface RankingBoardItem {
  rankNo: number;
  merchant: MerchantSummary;
  score: number;
  reason: string;
}

export interface RankingCardSummary {
  id: number;
  title: string;
  summary: string;
  merchantId: number | null;
  merchantName: string | null;
  boardType: string;
}

export interface RankingListItem {
  id: number;
  boardType: string;
  title: string;
  summary: string;
  topMerchantId: number | null;
  topMerchantName: string | null;
  topGuideId: number | null;
  topGuideTitle: string | null;
}

export interface RankingDetail {
  id: number;
  boardType: string;
  title: string;
  summary: string;
  topMerchants: RelatedMerchantSummary[];
  featuredContents: ContentFeedItem[];
}

export interface RankingCardDetail extends RankingDetail {}

export interface BenefitCardSummary {
  id: number;
  title: string;
  subtitle: string;
  highlight: string;
  merchantId: string | null;
}

export interface HomeChannel {
  key: string;
  title: string;
  active: boolean;
}

export interface HomeCategoryItem {
  id: number;
  title: string;
  icon: string;
  categoryKey: string;
}

export type HomeFeedItemType = 'CONTENT' | 'RANKING' | 'BENEFIT' | 'MERCHANT';

export interface HomeFeedItem {
  type: HomeFeedItemType;
  key: string;
  content: ContentSummary | null;
  ranking: RankingCardSummary | null;
  benefit: BenefitCardSummary | null;
  merchant: MerchantSummary | null;
}

export interface HomeFeedResult {
  categories: HomeCategoryItem[];
  rankingCards: RankingCardSummary[];
  benefitCards: BenefitCardSummary[];
  items: HomeFeedItem[];
  pageNo: number;
  pageSize: number;
  hasMore: boolean;
}

export interface UserGrowthInfo {
  currentLevel: number;
  currentGrowthValue: number;
  nextLevelThreshold: number;
  growthProgress: number;
  badges: BadgeInfo[];
  growthRecords: GrowthRecordItem[];
  growthRuleSummary: string[];
}

export interface HomeFeedBlock {
  blockType: string;
  title: string;
  items: Array<PostSummary | MerchantSummary | RankingBoardItem | Record<string, unknown>>;
}

export interface MapPoiItem {
  merchantId: number;
  name: string;
  score: number;
  lat: number;
  lng: number;
  categoryIcon: string;
}

export interface MapCategoryChip {
  key: string;
  title: string;
  category?: string;
}

export interface MapMerchantDrawer {
  merchant: MerchantSummary;
  distanceText: string;
  rating: number;
  avgPrice: number;
  couponBrief: string;
}

export interface MapPoiDrawerDetail extends MapMerchantDrawer {}

export interface SearchSuggestItem {
  type: 'MERCHANT' | 'DISTRICT' | 'CATEGORY' | string;
  keyword: string;
  merchantId: number | null;
  districtId: number | null;
  categoryId: number | null;
}

export interface MerchantSearchParams {
  cityId?: number;
  keyword?: string;
  categoryId?: number;
  districtId?: number;
  distance?: string;
  priceRange?: string;
  sort?: 'recommend' | 'distance' | 'rating' | 'price';
  pageNo?: number;
  pageSize?: number;
}

export interface MerchantReviewKeyword {
  keyword: string;
  count: number;
}

export interface MerchantReviewSummary {
  summary: string;
  keywords: MerchantReviewKeyword[];
  totalReviews: number;
}

export interface PublishCenterOption {
  optionKey: string;
  title: string;
  subtitle: string;
  icon: string;
}

export interface PostPublishRequest {
  postType: ContentType;
  title: string;
  content: string;
  cityId: number;
  districtId?: number;
  status?: ContentStatus;
  mediaList?: PostMediaItem[];
  merchantIds?: number[];
  topicIds?: number[];
  placeNote?: string;
}

export interface PostPublishResult {
  postId: number;
  status: ContentStatus;
}

export interface CheckinRequest {
  merchantId: number;
  cityId: number;
  districtId?: number;
  content: string;
  mediaList?: PostMediaItem[];
}

export interface PlaceMarkRequest {
  merchantId: number;
  cityId: number;
  districtId?: number;
  title: string;
  content: string;
  mediaList?: PostMediaItem[];
}

export interface MediaUploadResponse {
  mediaType: 'IMAGE' | 'VIDEO';
  mediaUrl: string;
  coverUrl: string;
}

export interface SocialMessageSummary {
  likeCount: number;
  favoriteCount: number;
  helpfulCount: number;
  commentMentionCount: number;
  newFollowerCount: number;
}

export type MessageCategory = 'SOCIAL' | 'ORDER' | 'SYSTEM' | 'CUSTOMER_SERVICE';

export type ProfileContentTab = 'DYNAMIC' | 'NOTE' | 'REVIEW';

export interface SocialMessageSummaryItem {
  key: 'LIKE_FAVORITE_HELPFUL' | 'COMMENT_MENTION' | 'NEW_FOLLOWER';
  title: string;
  description: string;
  count: number;
}

export interface MessageActor {
  userId: number | null;
  nickname: string | null;
  avatar: string | null;
}

export interface MessageListItem {
  id: string;
  category: MessageCategory;
  subType: string;
  title: string;
  content: string;
  isRead: boolean;
  createdAt: string;
  actor: MessageActor | null;
  cover: string | null;
  targetType: string | null;
  targetId: number | null;
  actionText: string;
}

export interface ProfileQuickAction {
  key: string;
  title: string;
  icon: string;
  route?: string;
  count?: number;
}

export interface ProfileDashboard {
  user: UserProfile;
  level: number;
  growthValue: number;
  nextLevelValue: number;
  badges: BadgeInfo[];
  fansCount: number;
  followCount: number;
  likedCount: number;
  footprintStats: FootprintStats;
  tasteProfileSummary: string | null;
  favoriteMerchantCount: number;
  favoritePostCount: number;
  pendingReviewCount: number;
  recentBrowseCount: number;
  availableCouponCount: number;
  dynamicCount: number;
  noteCount: number;
  reviewCount: number;
  quickActions: ProfileQuickAction[];
}

export interface FootprintStats {
  countryCount: number;
  cityCount: number;
  checkinCount: number;
}

export interface TasteProfile {
  mealCount: number;
  categoryUnlockedCount: number;
  summary: string | null;
}

export interface GrowthRecordItem {
  eventType: string;
  growthValue: number;
  bizId: number | null;
  createdAt: string;
}

export interface FavoriteMerchantItem {
  merchantId: number;
  merchantName: string;
  cover: string;
  rating: number;
  saleCount: number;
  avgPrice: number;
  distanceText: string;
  couponBrief: string;
  favoritedAt: string;
}

export interface FavoritePostItem {
  postId: number;
  postType: ContentType;
  title: string;
  cover: string;
  authorId: number;
  authorName: string;
  authorAvatar: string;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  favoritedAt: string;
}

export interface RecentBrowseItem {
  id: number;
  targetType: string;
  targetId: number;
  merchantId: number | null;
  cover: string | null;
  title: string | null;
  browsedAt: string;
}

export interface UserReviewListItem {
  reviewId: number;
  orderId: number;
  merchantId: number;
  merchantName: string;
  score: number;
  content: string;
  likeCount: number;
  createdAt: string;
}

export interface ProfileInsights {
  footprintStats: FootprintStats;
  tasteProfile: TasteProfile;
  checkinCount: number;
  recentBrowse: RecentBrowseItem[];
  pendingReviewCount: number;
}

export interface MerchantAdminCouponCreateRequest {
  title: string;
  couponType: string;
  originPrice: number;
  salePrice: number;
  startTime: string;
  endTime: string;
  limitPerUser: number;
  description: string;
  totalStock: number;
}

export interface MerchantAdminActionResponse {
  targetId: number;
  status: string;
  message: string;
}

export interface MerchantAdminCouponItem {
  couponId: number;
  title: string;
  couponType: string;
  status: string;
  salePrice: number;
  originPrice: number;
  availableStock: number;
  startTime: string;
  endTime: string;
}

export interface MerchantAdminReviewItem {
  reviewId: number;
  userNickname: string;
  score: number;
  content: string;
  status: string;
  createdAt: string;
}

export interface MerchantAdminPostItem {
  postId: number;
  postType: string;
  title: string;
  authorName: string;
  relationType: string;
  status: string;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  publishedAt: string;
}

export interface MerchantVerifyRecordItem {
  recordId: number;
  orderNo: string;
  verifyCode: string;
  verifyResult: string;
  createdAt: string;
}

export interface AdminUserItem {
  userId: number;
  nickname: string;
  email: string;
  status: string;
  level: number | null;
  growthValue: number | null;
}

export interface AdminCouponItem {
  couponId: number;
  merchantId: number;
  merchantName: string;
  title: string;
  couponType: string;
  status: string;
  salePrice: number;
  availableStock: number;
  startTime: string;
  endTime: string;
}

export interface AdminCouponStatusRequest {
  status: string;
}

export interface AdminReviewAuditItem {
  reviewId: number;
  merchantName: string;
  userNickname: string;
  score: number;
  content: string;
  status: string;
  createdAt: string;
}

export interface AdminPostReviewItem {
  postId: number;
  postType: string;
  title: string;
  authorName: string;
  merchantName: string | null;
  status: string;
  publishedAt: string | null;
}

export interface AdminPostAuditRequest {
  status: string;
  reason?: string;
}

export interface AdminRankingConfigItem {
  boardId: number;
  boardType: string;
  title: string;
  summary: string;
  status: string;
  topMerchantName: string | null;
}

export interface AdminRankingUpdateRequest {
  title: string;
  summary: string;
  status: string;
}

export interface AdminGrowthConfig {
  publishNoteGrowth: number;
  publishGuideGrowth: number;
  checkinGrowth: number;
  contentLikedGrowth: number;
  contentFavoritedGrowth: number;
  badgeRuleSummary: string;
  updatedAt: string | null;
}

export interface AdminGrowthConfigRequest {
  publishNoteGrowth: number;
  publishGuideGrowth: number;
  checkinGrowth: number;
  contentLikedGrowth: number;
  contentFavoritedGrowth: number;
  badgeRuleSummary: string;
}

export interface AdminChatConfig {
  faqText: string;
  sensitiveWords: string;
  toolSwitches: Record<string, boolean>;
  humanTransferEnabled: boolean;
  updatedAt: string | null;
}

export interface AdminChatConfigRequest {
  faqText: string;
  sensitiveWords: string;
  toolSwitches: Record<string, boolean>;
  humanTransferEnabled: boolean;
}

export interface AdminConfigActionResponse {
  targetType: string;
  targetId: number;
  status: string;
  message: string;
}
