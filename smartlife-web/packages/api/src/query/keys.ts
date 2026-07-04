type QueryPrimitive = string | number | boolean | null | undefined;
type QueryParams = Record<string, QueryPrimitive>;

const withParams = <T extends readonly unknown[]>(scope: T, params?: QueryParams) =>
  (params ? [...scope, params] : scope) as readonly [...T, QueryParams?];

const createScope = <T extends string>(scope: T) => ({
  root: [scope] as const,
  list: (params?: QueryParams) => withParams([scope, 'list'] as const, params),
  detail: (id: QueryPrimitive) => [scope, 'detail', id] as const,
  infinite: (params?: QueryParams) => withParams([scope, 'infinite'] as const, params),
  meta: (params?: QueryParams) => withParams([scope, 'meta'] as const, params)
});

export const queryKeys = {
  app: createScope('app'),
  auth: createScope('auth'),
  city: createScope('city'),
  home: {
    ...createScope('home'),
    channels: ['home', 'channels'] as const,
    feed: {
      list: (params?: QueryParams) => withParams(['home', 'feed', 'list'] as const, params)
    }
  },
  map: {
    ...createScope('map'),
    pois: {
      list: (params?: QueryParams) => withParams(['map', 'pois', 'list'] as const, params)
    },
    drawer: {
      detail: (merchantId: QueryPrimitive) => ['map', 'drawer', 'detail', merchantId] as const
    }
  },
  merchant: {
    ...createScope('merchant'),
    list: (params?: QueryParams) => withParams(['merchant', 'list'] as const, params),
    detail: (id: QueryPrimitive) => ['merchant', 'detail', id] as const,
    coupons: (merchantId: QueryPrimitive) => ['merchant', 'coupons', merchantId] as const,
    reviewSummary: (merchantId: QueryPrimitive) => ['merchant', 'reviewSummary', merchantId] as const,
    reviews: (merchantId: QueryPrimitive, params?: QueryParams) =>
      withParams(['merchant', 'reviews', merchantId] as const, params)
  },
  coupon: {
    ...createScope('coupon'),
    detail: (couponId: QueryPrimitive) => ['coupon', 'detail', couponId] as const
  },
  flashSale: {
    ...createScope('flashSale'),
    stock: (couponId: QueryPrimitive) => ['flashSale', 'stock', couponId] as const,
    task: (taskNo: QueryPrimitive) => ['flashSale', 'task', taskNo] as const
  },
  search: {
    ...createScope('search'),
    suggest: {
      list: (params?: QueryParams) => withParams(['search', 'suggest', 'list'] as const, params)
    }
  },
  content: {
    ...createScope('content'),
    feed: {
      list: (params?: QueryParams) => withParams(['content', 'feed', 'list'] as const, params)
    },
    detail: (postId: QueryPrimitive) => ['content', 'detail', postId] as const,
    guideDetail: (postId: QueryPrimitive) => ['content', 'guideDetail', postId] as const,
    comments: (postId: QueryPrimitive, params?: QueryParams) =>
      withParams(['content', 'comments', postId] as const, params)
  },
  creator: {
    ...createScope('creator'),
    detail: (userId: QueryPrimitive) => ['creator', 'detail', userId] as const,
    follows: (userId: QueryPrimitive, params?: QueryParams) =>
      withParams(['creator', 'follows', userId] as const, params),
    fans: (userId: QueryPrimitive, params?: QueryParams) =>
      withParams(['creator', 'fans', userId] as const, params)
  },
  ranking: {
    ...createScope('ranking'),
    list: (params?: QueryParams) => withParams(['ranking', 'list'] as const, params),
    detail: (boardId: QueryPrimitive) => ['ranking', 'detail', boardId] as const
  },
  order: {
    ...createScope('order'),
    preview: (params?: QueryParams) => withParams(['order', 'preview'] as const, params),
    list: (params?: QueryParams) => withParams(['order', 'list'] as const, params),
    detail: (orderNo: QueryPrimitive) => ['order', 'detail', orderNo] as const
  },
  message: {
    ...createScope('message'),
    socialSummary: ['message', 'socialSummary'] as const,
    list: (params?: QueryParams) => withParams(['message', 'list'] as const, params)
  },
  favorite: {
    ...createScope('favorite'),
    merchants: ['favorite', 'merchants'] as const,
    posts: ['favorite', 'posts'] as const
  },
  profile: {
    ...createScope('profile'),
    dashboard: ['profile', 'dashboard'] as const,
    insights: ['profile', 'insights'] as const,
    growth: ['profile', 'growth'] as const,
    reviews: ['profile', 'reviews'] as const
  },
  chat: {
    ...createScope('chat'),
    session: {
      detail: (sessionId: QueryPrimitive) => ['chat', 'session', 'detail', sessionId] as const,
      messages: (sessionId: QueryPrimitive) => ['chat', 'session', 'messages', sessionId] as const
    }
  },
  admin: {
    ...createScope('admin'),
    verify: createScope('adminVerify'),
    users: ['admin', 'users'] as const,
    coupons: ['admin', 'coupons'] as const,
    reviews: ['admin', 'reviews'] as const,
    posts: ['admin', 'posts'] as const,
    rankings: ['admin', 'rankings'] as const,
    growthConfig: ['admin', 'growthConfig'] as const,
    chatConfig: ['admin', 'chatConfig'] as const
  },
  merchantAdmin: {
    ...createScope('merchantAdmin'),
    coupons: ['merchantAdmin', 'coupons'] as const,
    reviews: ['merchantAdmin', 'reviews'] as const,
    posts: ['merchantAdmin', 'posts'] as const,
    verifyRecords: ['merchantAdmin', 'verifyRecords'] as const
  }
} as const;
