USE `smartlife`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

INSERT INTO `city` (`id`, `name`, `code`, `is_hot`) VALUES
  (1, '上海', 'SH', 1),
  (2, '杭州', 'HZ', 1);

INSERT INTO `district` (`id`, `city_id`, `name`, `longitude`, `latitude`) VALUES
  (1, 1, '静安寺', 121.445148, 31.224996),
  (2, 1, '徐家汇', 121.437520, 31.194176),
  (3, 2, '西湖', 120.141434, 30.259166);

INSERT INTO `merchant_category` (`id`, `name`, `icon`, `sort_order`) VALUES
  (1, '美食', 'icon-food', 10),
  (2, '咖啡', 'icon-coffee', 20),
  (3, '玩乐', 'icon-play', 30);

INSERT INTO `user` (`id`, `mobile`, `email`, `nickname`, `avatar`, `status`, `default_city_id`, `created_at`) VALUES
  (1, '13800000001', 'user1@smartlife.local', '小橙', 'https://example.com/avatar/user-1.jpg', 'ACTIVE', 1, '2026-05-01 10:00:00'),
  (2, '13800000002', 'user2@smartlife.local', '阿青', 'https://example.com/avatar/user-2.jpg', 'ACTIVE', 1, '2026-05-02 10:00:00'),
  (3, '13800000003', 'user3@smartlife.local', '松果', 'https://example.com/avatar/user-3.jpg', 'ACTIVE', 2, '2026-05-03 10:00:00'),
  (4, '13800000004', 'mia@example.com', 'Mia探店', 'https://example.com/avatar/user-4.jpg', 'ACTIVE', 1, '2026-05-04 09:00:00'),
  (5, '13800000005', 'neo@example.com', 'Neo攻略局', 'https://example.com/avatar/user-5.jpg', 'ACTIVE', 1, '2026-05-04 12:00:00');

INSERT INTO `creator_profile` (
  `user_id`, `bio`, `background_image`, `level`, `growth_value`, `fans_count`, `follow_count`, `like_received_count`, `footprint_stats`, `taste_profile_summary`
) VALUES
  (1, '热衷本地生活探索，偏爱高分餐厅和周末小众玩法。', 'https://example.com/creator/bg-1.jpg', 3, 860, 128, 64, 512, JSON_OBJECT('cities', 2, 'merchants', 18), '爱看环境感、重视性价比'),
  (2, '咖啡和轻食爱好者，喜欢做城市散步攻略。', 'https://example.com/creator/bg-2.jpg', 2, 420, 76, 42, 208, JSON_OBJECT('cities', 1, 'merchants', 11), '偏清淡，喜欢有设计感的小店'),
  (3, '杭州周边探索爱好者，偏爱小众玩乐和夜间活动。', 'https://example.com/creator/bg-3.jpg', 4, 1020, 96, 38, 468, JSON_OBJECT('cities', 2, 'merchants', 15), '偏体验型消费，重视氛围和沉浸感'),
  (4, '热衷发现隐藏菜单和咖啡馆设计细节。', 'https://example.com/creator/bg-4.jpg', 5, 1310, 186, 72, 860, JSON_OBJECT('cities', 1, 'merchants', 26), '偏高颜值空间与轻社交场景'),
  (5, '擅长整理可直接照着走的城市攻略路线。', 'https://example.com/creator/bg-5.jpg', 6, 1680, 245, 91, 1128, JSON_OBJECT('cities', 3, 'merchants', 34), '重视路线效率、商圈组合与消费节奏');

INSERT INTO `merchant` (
  `id`, `name`, `category_id`, `district_id`, `address`, `longitude`, `latitude`, `avg_price`, `rating`, `sale_count`, `status`, `business_hours`
) VALUES
  (1, '暮色小馆', 1, 1, '上海市静安区愚园路88号', 121.443125, 31.225408, 128.00, 4.70, 2560, 'OPEN', '10:00-22:00'),
  (2, '晴空咖啡', 2, 2, '上海市徐汇区天钥桥路116号', 121.436928, 31.193882, 42.00, 4.60, 1340, 'OPEN', '08:00-20:30'),
  (3, '湖边放映室', 3, 3, '杭州市西湖区曙光路52号', 120.139801, 30.258720, 88.00, 4.80, 980, 'OPEN', '11:00-23:00');

INSERT INTO `merchant_tag` (`id`, `name`, `tag_type`) VALUES
  (1, '高分精选', 'QUALITY'),
  (2, '适合约会', 'SCENE'),
  (3, '下午茶', 'SCENE'),
  (4, '出片', 'CONTENT');

INSERT INTO `merchant_tag_rel` (`merchant_id`, `tag_id`) VALUES
  (1, 1),
  (1, 2),
  (2, 3),
  (2, 4),
  (3, 1),
  (3, 4);

INSERT INTO `coupon` (
  `id`, `merchant_id`, `title`, `coupon_type`, `origin_price`, `sale_price`, `start_time`, `end_time`, `status`, `limit_per_user`, `description`
) VALUES
  (1, 1, '双人晚市套餐', 'GROUPON', 198.00, 158.00, '2026-05-01 00:00:00', '2026-06-30 23:59:59', 'ONGOING', 1, '含招牌主菜和甜品各 2 份。'),
  (2, 2, '咖啡双杯特惠', 'DISCOUNT', 58.00, 45.00, '2026-05-01 00:00:00', '2026-05-31 23:59:59', 'ONGOING', 2, '工作日下午可用。'),
  (3, 3, '夜场观影单人票', 'FLASH_SALE', 128.00, 88.00, '2026-05-10 18:00:00', '2026-05-20 23:59:59', 'NOT_STARTED', 1, '限量秒杀场次。');

INSERT INTO `coupon_stock` (`coupon_id`, `total_stock`, `available_stock`, `sold_stock`) VALUES
  (1, 300, 128, 172),
  (2, 500, 221, 279),
  (3, 120, 120, 0);

INSERT INTO `post_topic` (`id`, `name`, `status`) VALUES
  (1, '周末吃什么', 'ACTIVE'),
  (2, '城市散步', 'ACTIVE'),
  (3, '氛围感餐厅', 'ACTIVE'),
  (4, '夜游灵感', 'ACTIVE'),
  (5, '咖啡探店', 'ACTIVE'),
  (6, '情侣约会', 'ACTIVE');

INSERT INTO `badge_definition` (`id`, `name`, `badge_type`, `description`, `status`) VALUES
  (1, '城市探路者', 'CREATOR', '持续输出高质量城市内容的作者徽章', 'ACTIVE'),
  (2, '高分推荐官', 'QUALITY', '被用户多次收藏与点赞的内容作者', 'ACTIVE'),
  (3, '榜单上榜作者', 'RANKING', '关联内容多次进入榜单推荐', 'ACTIVE'),
  (4, '攻略创作者', 'GUIDE', '发布过攻略内容的创作者徽章', 'ACTIVE'),
  (5, '打卡达人', 'CHECKIN', '完成打卡发布并持续记录足迹的用户徽章', 'ACTIVE');

INSERT INTO `user_badge` (`id`, `user_id`, `badge_id`, `awarded_at`) VALUES
  (1, 1, 1, '2026-05-06 09:00:00'),
  (2, 2, 2, '2026-05-06 10:00:00'),
  (3, 4, 1, '2026-05-07 09:00:00'),
  (4, 4, 2, '2026-05-07 09:30:00'),
  (5, 5, 3, '2026-05-07 10:00:00');

INSERT INTO `user_follow` (`id`, `user_id`, `followed_user_id`, `created_at`) VALUES
  (1, 1, 4, '2026-05-08 09:00:00'),
  (2, 2, 4, '2026-05-08 09:02:00'),
  (3, 3, 5, '2026-05-08 19:00:00'),
  (4, 4, 5, '2026-05-08 19:05:00');

INSERT INTO `merchant_operator` (`id`, `user_id`, `merchant_id`, `role_code`, `status`, `created_at`) VALUES
  (1, 1, 1, 'MERCHANT_OPERATOR', 'ACTIVE', '2026-05-08 10:00:00');

INSERT INTO `user_coupon_claim` (
  `id`, `coupon_id`, `user_id`, `merchant_id`, `claim_type`, `status`, `claimed_at`, `expire_at`, `used_at`
) VALUES
  (1, 1, 1, 1, 'DIRECT', 'USED', '2026-05-08 18:30:00', '2026-06-30 23:59:59', '2026-05-08 20:05:00'),
  (2, 1, 2, 1, 'DIRECT', 'USED', '2026-05-08 18:45:00', '2026-06-30 23:59:59', '2026-05-08 20:40:00'),
  (3, 2, 3, 2, 'DIRECT', 'USED', '2026-05-08 14:50:00', '2026-05-31 23:59:59', '2026-05-08 15:20:00');

INSERT INTO `orders` (
  `id`, `order_no`, `user_id`, `merchant_id`, `coupon_id`, `claim_id`, `source_type`, `status`,
  `pay_amount`, `pay_time`, `verify_code`, `verified_at`, `refund_reason`,
  `after_sale_status`, `after_sale_reason`, `after_sale_applied_at`, `after_sale_handled_at`
) VALUES
  (1, 'SL202605080001', 1, 1, 1, 1, 'NORMAL', 'COMPLETED', 158.00, '2026-05-08 19:00:00', 'VCODE1001', '2026-05-08 20:05:00', NULL, NULL, NULL, NULL, NULL),
  (2, 'SL202605080002', 2, 1, 1, 2, 'NORMAL', 'COMPLETED', 158.00, '2026-05-08 19:20:00', 'VCODE1002', '2026-05-08 20:40:00', NULL, NULL, NULL, NULL, NULL),
  (3, 'SL202605080003', 3, 2, 2, 3, 'NORMAL', 'COMPLETED', 45.00, '2026-05-08 15:00:00', 'VCODE1003', '2026-05-08 15:20:00', NULL, NULL, NULL, NULL, NULL);

INSERT INTO `order_item` (`id`, `order_id`, `coupon_snapshot_title`, `origin_price`, `sale_price`, `quantity`) VALUES
  (1, 1, '双人晚市套餐', 198.00, 158.00, 1),
  (2, 2, '双人晚市套餐', 198.00, 158.00, 1),
  (3, 3, '咖啡双杯特惠', 58.00, 45.00, 1);

INSERT INTO `verification_record` (`id`, `order_id`, `merchant_id`, `operator_id`, `verify_code`, `verify_result`, `created_at`) VALUES
  (1, 1, 1, 1, 'VCODE1001', 'SUCCESS', '2026-05-08 20:05:00'),
  (2, 2, 1, 1, 'VCODE1002', 'SUCCESS', '2026-05-08 20:40:00'),
  (3, 3, 2, 1, 'VCODE1003', 'SUCCESS', '2026-05-08 15:20:00');

INSERT INTO `review` (`id`, `order_id`, `merchant_id`, `user_id`, `score`, `content`, `like_count`, `status`, `created_at`) VALUES
  (1, 1, 1, 1, 5, '环境很稳，灯光漂亮，适合约会。', 0, 'PUBLISHED', '2026-05-08 19:10:00'),
  (2, 2, 1, 2, 4, '套餐性价比不错，甜品表现比预期更好。', 0, 'PUBLISHED', '2026-05-08 20:00:00'),
  (3, 3, 2, 3, 5, '散步到这家店歇脚正好，拿铁很稳。', 0, 'PUBLISHED', '2026-05-08 15:30:00');

INSERT INTO `review_image` (`id`, `review_id`, `image_url`, `sort_order`) VALUES
  (1, 1, 'https://example.com/review/review-1-image-1.jpg', 1),
  (2, 1, 'https://example.com/review/review-1-image-2.jpg', 2),
  (3, 2, 'https://example.com/review/review-2-image-1.jpg', 1);

INSERT INTO `favorite_merchant` (`user_id`, `merchant_id`, `created_at`) VALUES
  (1, 1, '2026-05-09 10:00:00'),
  (1, 2, '2026-05-09 10:05:00');

INSERT INTO `post` (
  `id`, `author_id`, `post_type`, `title`, `content`, `city_id`, `district_id`, `status`,
  `like_count`, `favorite_count`, `comment_count`, `share_count`, `published_at`
) VALUES
  (1, 1, 'NOTE', '静安区适合约会的小馆子，夜景和味道都在线', '这家店的灯光和出品都很稳，适合第一次约会，也适合下班后放松吃饭。', 1, 1, 'PUBLISHED', 326, 148, 28, 17, '2026-05-05 20:00:00'),
  (2, 2, 'GUIDE', '徐家汇半日散步攻略：咖啡、书店和安静街角', '从地铁口出来一路逛到老街区，路线轻松，适合周末不赶时间慢慢走。', 1, 2, 'PUBLISHED', 188, 120, 16, 12, '2026-05-06 14:30:00'),
  (3, 4, 'NOTE', '徐家汇这家咖啡馆太适合一个人放空了', '二楼靠窗位很安静，光线好，出片也稳，工作日下午基本不用排队。', 1, 2, 'PUBLISHED', 426, 235, 36, 22, '2026-05-07 15:10:00'),
  (4, 5, 'GUIDE', '静安寺晚间约会路线：晚餐、散步和小酒馆一条线拿下', '从暮色小馆开始，沿着愚园路慢慢散步，最后去附近的小酒馆收尾，节奏刚好。', 1, 1, 'PUBLISHED', 512, 338, 42, 31, '2026-05-08 18:20:00'),
  (5, 3, 'SHORT_VIDEO', '西湖边夜场观影真的太上头了', '临湖夜风配上沉浸式观影，氛围感比白天强很多，适合周末晚上来。', 2, 3, 'PUBLISHED', 286, 144, 18, 15, '2026-05-08 21:00:00'),
  (6, 4, 'NOTE', '静安区新开的甜品酒吧，适合和朋友二刷', '甜品和低度酒搭配得很好，空间设计也很完整，晚上八点后气氛更好。', 1, 1, 'PUBLISHED', 178, 91, 12, 8, '2026-05-09 20:40:00');

INSERT INTO `post_media` (`id`, `post_id`, `media_type`, `media_url`, `cover_url`, `sort_order`) VALUES
  (1, 1, 'IMAGE', 'https://example.com/post/post-1-image-1.jpg', 'https://example.com/post/post-1-cover.jpg', 1),
  (2, 1, 'IMAGE', 'https://example.com/post/post-1-image-2.jpg', NULL, 2),
  (3, 2, 'IMAGE', 'https://example.com/post/post-2-image-1.jpg', 'https://example.com/post/post-2-cover.jpg', 1),
  (4, 3, 'IMAGE', 'https://example.com/post/post-3-image-1.jpg', 'https://example.com/post/post-3-cover.jpg', 1),
  (5, 3, 'IMAGE', 'https://example.com/post/post-3-image-2.jpg', NULL, 2),
  (6, 4, 'IMAGE', 'https://example.com/post/post-4-image-1.jpg', 'https://example.com/post/post-4-cover.jpg', 1),
  (7, 4, 'IMAGE', 'https://example.com/post/post-4-image-2.jpg', NULL, 2),
  (8, 5, 'VIDEO', 'https://example.com/post/post-5-video-1.mp4', 'https://example.com/post/post-5-cover.jpg', 1),
  (9, 6, 'IMAGE', 'https://example.com/post/post-6-image-1.jpg', 'https://example.com/post/post-6-cover.jpg', 1);

INSERT INTO `post_topic_rel` (`post_id`, `topic_id`) VALUES
  (1, 1),
  (1, 3),
  (2, 2),
  (3, 5),
  (4, 6),
  (4, 4),
  (5, 4),
  (6, 3);

INSERT INTO `post_merchant_rel` (`post_id`, `merchant_id`, `relation_type`) VALUES
  (1, 1, 'PRIMARY'),
  (2, 2, 'RELATED'),
  (3, 2, 'PRIMARY'),
  (4, 1, 'PRIMARY'),
  (4, 2, 'RELATED'),
  (5, 3, 'PRIMARY'),
  (6, 1, 'RELATED');

INSERT INTO `post_comment` (`id`, `post_id`, `user_id`, `content`, `status`, `created_at`) VALUES
  (1, 3, 1, '这家我也去过，二楼靠窗位确实很舒服。', 'PUBLISHED', '2026-05-08 09:10:00'),
  (2, 3, 2, '咖啡豆偏坚果香吗？', 'PUBLISHED', '2026-05-08 09:40:00'),
  (3, 4, 1, '路线很实用，周末直接照着走。', 'PUBLISHED', '2026-05-08 20:00:00'),
  (4, 4, 4, '最后一站的小酒馆有没有推荐座位？', 'PUBLISHED', '2026-05-08 20:35:00'),
  (5, 5, 2, '夜场氛围看起来真的不错。', 'PUBLISHED', '2026-05-09 08:20:00');

INSERT INTO `post_like` (`id`, `post_id`, `user_id`, `created_at`) VALUES
  (1, 3, 1, '2026-05-08 09:05:00'),
  (2, 3, 2, '2026-05-08 09:06:00'),
  (3, 4, 2, '2026-05-08 20:10:00'),
  (4, 4, 4, '2026-05-08 20:15:00'),
  (5, 5, 1, '2026-05-09 08:10:00');

INSERT INTO `post_favorite` (`id`, `post_id`, `user_id`, `created_at`) VALUES
  (1, 3, 1, '2026-05-08 09:08:00'),
  (2, 4, 2, '2026-05-08 20:11:00'),
  (3, 4, 3, '2026-05-08 20:12:00'),
  (4, 5, 2, '2026-05-09 08:11:00');

INSERT INTO `ranking_board` (`id`, `board_type`, `city_id`, `category_id`, `title`, `description`, `status`, `publish_time`) VALUES
  (1, 'CITY_POPULAR', 1, NULL, '上海热门榜', '本周收藏与浏览热度最高的热门去处。', 'PUBLISHED', '2026-05-09 09:00:00'),
  (2, 'CITY_REPUTATION', 1, NULL, '上海口碑榜', '评分稳定、复购率高的餐饮与咖啡店。', 'PUBLISHED', '2026-05-09 09:10:00'),
  (3, 'CATEGORY_TOP', 1, 2, '上海咖啡馆出片榜', '适合约会、拍照和长时间停留的高分咖啡馆。', 'PUBLISHED', '2026-05-09 10:00:00');

INSERT INTO `ranking_board_item` (`id`, `board_id`, `merchant_id`, `rank_no`, `score`, `reason`) VALUES
  (1, 1, 1, 1, 4.90, '夜景氛围和约会体验反馈稳定'),
  (2, 1, 2, 2, 4.70, '散步路线上的高频停留店铺'),
  (3, 2, 1, 1, 96.00, '服务、环境与出品均衡'),
  (4, 2, 3, 2, 95.00, '活动体验与空间感评价突出'),
  (5, 3, 2, 1, 97.50, '空间设计与停留体验评分稳定'),
  (6, 3, 1, 2, 95.20, '晚间氛围和约会反馈突出');

INSERT INTO `recent_browse` (`id`, `user_id`, `target_type`, `target_id`, `merchant_id`, `cover`, `title`, `browsed_at`) VALUES
  (1, 1, 'MERCHANT', 1, 1, 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=600&q=80', '深夜食堂·静安店', '2026-05-09 08:00:00'),
  (2, 1, 'POST', 1, 1, 'https://images.unsplash.com/photo-1482049016688-2d3e1b311543?auto=format&fit=crop&w=600&q=80', '静安区适合约会的小馆子，夜景和味道都在线', '2026-05-09 06:00:00'),
  (3, 1, 'GUIDE', 3, 2, 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=600&q=80', '上海周末微度假吃喝玩乐攻略', '2026-05-09 02:00:00');

INSERT INTO `message_read_cursor` (`user_id`, `social_read_at`, `order_read_at`, `system_read_at`, `customer_service_read_at`, `updated_at`) VALUES
  (1, '2026-05-06 12:00:00', '2026-05-08 12:00:00', '2026-05-08 12:00:00', '2026-05-09 00:00:00', '2026-05-09 00:00:00');

INSERT INTO `user_growth` (`id`, `user_id`, `event_type`, `growth_value`, `biz_id`, `created_at`) VALUES
  (1, 1, 'PUBLISH_NOTE', 20, 1, '2026-05-02 12:00:00'),
  (2, 1, 'PUBLISH_GUIDE', 30, 3, '2026-05-03 12:00:00'),
  (3, 1, 'CHECKIN', 15, 4, '2026-05-04 12:00:00'),
  (4, 1, 'CONTENT_LIKED', 5, 1, '2026-05-05 12:00:00'),
  (5, 1, 'CONTENT_FAVORITED', 8, 1, '2026-05-06 12:00:00');

INSERT INTO `chat_session` (
  `id`, `user_id`, `merchant_id`, `order_id`, `status`, `source`, `context_payload`,
  `transfer_status`, `transfer_reason`, `closed_reason`, `created_at`, `closed_at`, `last_message_at`
) VALUES
  (1, 1, 1, NULL, 'OPEN', 'MERCHANT_DETAIL', JSON_OBJECT('merchantId', 1, 'sourcePage', 'MERCHANT_DETAIL'), 'NONE', NULL, NULL, '2026-05-09 09:30:00', NULL, '2026-05-09 10:00:00');

INSERT INTO `chat_message` (
  `id`, `session_id`, `sender_type`, `message_type`, `content`, `structured_payload`,
  `sender_id`, `reply_status`, `tool_name`, `created_at`
) VALUES
  (1, 1, 'USER', 'TEXT', '这家店现在有什么优惠券？', NULL, 1, 'SUCCESS', NULL, '2026-05-09 09:31:00'),
  (2, 1, 'AI', 'TEXT_WITH_CARD', '当前这家店有可领取的优惠券，你可以直接查看优惠力度和有效期。', JSON_ARRAY(JSON_OBJECT('cardType', 'COUPON', 'couponId', 1, 'title', '双人晚餐套餐', 'salePrice', 168.0)), NULL, 'SUCCESS', 'list_coupons', '2026-05-09 09:32:00');

INSERT INTO `admin_growth_config` (
  `id`, `publish_note_growth`, `publish_guide_growth`, `checkin_growth`,
  `content_liked_growth`, `content_favorited_growth`, `badge_rule_summary`, `updated_by`, `updated_at`
) VALUES
  (1, 20, 30, 15, 5, 8, '首次发布、攻略创作者、高分推荐官、打卡达人四类徽章规则已启用。', 1, '2026-05-09 11:00:00');

INSERT INTO `admin_chat_config` (
  `id`, `faq_text`, `sensitive_words`, `tool_switches`, `human_transfer_enabled`, `updated_by`, `updated_at`
) VALUES
  (1, '券使用规则、退款说明、核销说明、内容推荐说明', '退款欺诈,外挂,越权查询', JSON_OBJECT('query_merchant', true, 'list_coupons', true, 'get_order_status', true, 'search_posts', true, 'list_rankings', true, 'create_after_sale_ticket', true), 1, 1, '2026-05-09 11:10:00');

INSERT INTO `message` (`id`, `user_id`, `message_type`, `title`, `content`, `is_read`, `biz_id`, `created_at`) VALUES
  (1, 1, 'LIKE', '你的笔记收到了新点赞', '阿青赞了你的《静安区适合约会的小馆子，夜景和味道都在线》。', 0, 1, '2026-05-07 10:20:00'),
  (2, 1, 'NEW_FOLLOWER', '你有一位新粉丝', '松果刚刚关注了你，去看看 TA 的主页。', 0, 3, '2026-05-07 12:05:00'),
  (3, 2, 'COMMENT_MENTION', '有人在评论中提到了你', '小橙在攻略评论中 @了你，邀请你一起更新周末路线。', 1, 2, '2026-05-07 15:40:00'),
  (4, 1, 'ORDER', '订单已支付', '你的「双人晚餐套餐」已支付成功，核销码已生成。', 0, 1, '2026-05-09 05:00:00'),
  (5, 1, 'SYSTEM', '成长值已更新', '你因发布攻略和获得收藏，成长值已提升，快去查看新徽章。', 0, 1, '2026-05-09 00:00:00'),
  (6, 1, 'CUSTOMER_SERVICE', '客服回复了你', '关于套餐是否支持周末使用的问题，客服已给出最新答复。', 0, 1, '2026-05-09 07:00:00'),
  (7, 1, 'CUSTOMER_SERVICE', '客服会话已创建', '你已发起商户咨询，会话中可继续查询优惠券、订单和推荐理由。', 0, 1, '2026-05-09 09:33:00');

SET FOREIGN_KEY_CHECKS = 1;
