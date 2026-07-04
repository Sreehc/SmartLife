-- SmartLife database initialization script
-- Merged from the historical schema and migration SQL files.

CREATE DATABASE IF NOT EXISTS `smartlife`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `smartlife`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `ai_tool_call_log`;
DROP TABLE IF EXISTS `chat_message`;
DROP TABLE IF EXISTS `chat_session`;
DROP TABLE IF EXISTS `message_read_cursor`;
DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `favorite_merchant`;
DROP TABLE IF EXISTS `review_image`;
DROP TABLE IF EXISTS `review`;
DROP TABLE IF EXISTS `verification_record`;
DROP TABLE IF EXISTS `order_item`;
DROP TABLE IF EXISTS `flash_sale_task`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `user_coupon_claim`;
DROP TABLE IF EXISTS `merchant_operator`;
DROP TABLE IF EXISTS `coupon_stock`;
DROP TABLE IF EXISTS `ranking_board_item`;
DROP TABLE IF EXISTS `ranking_board`;
DROP TABLE IF EXISTS `user_badge`;
DROP TABLE IF EXISTS `badge_definition`;
DROP TABLE IF EXISTS `user_growth`;
DROP TABLE IF EXISTS `creator_profile`;
DROP TABLE IF EXISTS `recent_browse`;
DROP TABLE IF EXISTS `user_follow`;
DROP TABLE IF EXISTS `post_favorite`;
DROP TABLE IF EXISTS `post_like`;
DROP TABLE IF EXISTS `post_comment`;
DROP TABLE IF EXISTS `post_merchant_rel`;
DROP TABLE IF EXISTS `post_topic_rel`;
DROP TABLE IF EXISTS `post_topic`;
DROP TABLE IF EXISTS `post_media`;
DROP TABLE IF EXISTS `post`;
DROP TABLE IF EXISTS `admin_chat_config`;
DROP TABLE IF EXISTS `admin_growth_config`;
DROP TABLE IF EXISTS `user_refresh_token`;
DROP TABLE IF EXISTS `email_login_code`;
DROP TABLE IF EXISTS `coupon`;
DROP TABLE IF EXISTS `merchant_tag_rel`;
DROP TABLE IF EXISTS `merchant_tag`;
DROP TABLE IF EXISTS `merchant`;
DROP TABLE IF EXISTS `merchant_category`;
DROP TABLE IF EXISTS `district`;
DROP TABLE IF EXISTS `city`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `mobile` VARCHAR(20) NOT NULL,
  `email` VARCHAR(128) DEFAULT NULL,
  `nickname` VARCHAR(64) NOT NULL,
  `avatar` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  `default_city_id` BIGINT UNSIGNED DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mobile` (`mobile`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_default_city_id` (`default_city_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户基础资料与账号状态';

CREATE TABLE `city` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `code` VARCHAR(32) NOT NULL,
  `is_hot` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市基础数据';

CREATE TABLE `district` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `city_id` BIGINT UNSIGNED NOT NULL,
  `name` VARCHAR(64) NOT NULL,
  `longitude` DECIMAL(10, 6) DEFAULT NULL,
  `latitude` DECIMAL(10, 6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_city_id` (`city_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商圈或行政区数据';

CREATE TABLE `merchant_category` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `icon` VARCHAR(255) DEFAULT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户品类';

CREATE TABLE `merchant` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(128) NOT NULL,
  `category_id` BIGINT UNSIGNED NOT NULL,
  `district_id` BIGINT UNSIGNED NOT NULL,
  `address` VARCHAR(255) NOT NULL,
  `longitude` DECIMAL(10, 6) DEFAULT NULL,
  `latitude` DECIMAL(10, 6) DEFAULT NULL,
  `avg_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `rating` DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
  `sale_count` INT NOT NULL DEFAULT 0,
  `status` VARCHAR(32) NOT NULL DEFAULT 'OPEN',
  `business_hours` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_district_id` (`district_id`),
  KEY `idx_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户主体信息';

CREATE TABLE `merchant_tag` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `tag_type` VARCHAR(32) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户标签定义';

CREATE TABLE `merchant_tag_rel` (
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `tag_id` BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (`merchant_id`, `tag_id`),
  UNIQUE KEY `uk_merchant_tag` (`merchant_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户与标签多对多关系';

CREATE TABLE `coupon` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `title` VARCHAR(128) NOT NULL,
  `coupon_type` VARCHAR(32) NOT NULL,
  `origin_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `sale_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NOT NULL,
  `status` VARCHAR(32) NOT NULL,
  `limit_per_user` INT NOT NULL DEFAULT 1,
  `description` TEXT,
  PRIMARY KEY (`id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_status_time` (`status`, `start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券活动主体';

CREATE TABLE `post` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `author_id` BIGINT UNSIGNED NOT NULL,
  `post_type` VARCHAR(32) NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `content` MEDIUMTEXT,
  `city_id` BIGINT UNSIGNED DEFAULT NULL,
  `district_id` BIGINT UNSIGNED DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL,
  `like_count` INT NOT NULL DEFAULT 0,
  `favorite_count` INT NOT NULL DEFAULT 0,
  `comment_count` INT NOT NULL DEFAULT 0,
  `share_count` INT NOT NULL DEFAULT 0,
  `published_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_author_status` (`author_id`, `status`),
  KEY `idx_city_status` (`city_id`, `status`),
  KEY `idx_post_type_status` (`post_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区内容主表';

CREATE TABLE `post_media` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT UNSIGNED NOT NULL,
  `media_type` VARCHAR(32) NOT NULL,
  `media_url` VARCHAR(255) NOT NULL,
  `cover_url` VARCHAR(255) DEFAULT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容媒体资源';

CREATE TABLE `post_topic` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容话题定义';

CREATE TABLE `post_topic_rel` (
  `post_id` BIGINT UNSIGNED NOT NULL,
  `topic_id` BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (`post_id`, `topic_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容与话题多对多关系';

CREATE TABLE `post_merchant_rel` (
  `post_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `relation_type` VARCHAR(32) NOT NULL DEFAULT 'RELATED',
  PRIMARY KEY (`post_id`, `merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容与商户关联关系';

CREATE TABLE `post_comment` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `content` TEXT NOT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'PUBLISHED',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_comment_post_id` (`post_id`),
  KEY `idx_post_comment_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容评论';

CREATE TABLE `post_like` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user_like` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户点赞内容';

CREATE TABLE `post_favorite` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user_favorite` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏内容';

CREATE TABLE `user_follow` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `followed_user_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_followed` (`user_id`, `followed_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系';

CREATE TABLE `creator_profile` (
  `user_id` BIGINT UNSIGNED NOT NULL,
  `bio` VARCHAR(255) DEFAULT NULL,
  `background_image` VARCHAR(255) DEFAULT NULL,
  `level` INT NOT NULL DEFAULT 1,
  `growth_value` INT NOT NULL DEFAULT 0,
  `fans_count` INT NOT NULL DEFAULT 0,
  `follow_count` INT NOT NULL DEFAULT 0,
  `like_received_count` INT NOT NULL DEFAULT 0,
  `footprint_stats` JSON DEFAULT NULL,
  `taste_profile_summary` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='创作者扩展资料';

CREATE TABLE `user_growth` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `event_type` VARCHAR(64) NOT NULL,
  `growth_value` INT NOT NULL,
  `biz_id` BIGINT UNSIGNED DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_growth_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成长值流水';

CREATE TABLE `badge_definition` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `badge_type` VARCHAR(32) NOT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='徽章规则定义';

CREATE TABLE `user_badge` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `badge_id` BIGINT UNSIGNED NOT NULL,
  `awarded_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_badge_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户获得的徽章';

CREATE TABLE `ranking_board` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `board_type` VARCHAR(32) NOT NULL,
  `city_id` BIGINT UNSIGNED DEFAULT NULL,
  `category_id` BIGINT UNSIGNED DEFAULT NULL,
  `title` VARCHAR(128) NOT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'PUBLISHED',
  `publish_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_board_city_id` (`city_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='榜单主表';

CREATE TABLE `ranking_board_item` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `board_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `rank_no` INT NOT NULL,
  `score` DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
  `reason` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_board_id` (`board_id`),
  KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='榜单明细';

CREATE TABLE `coupon_stock` (
  `coupon_id` BIGINT UNSIGNED NOT NULL,
  `total_stock` INT NOT NULL DEFAULT 0,
  `available_stock` INT NOT NULL DEFAULT 0,
  `sold_stock` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='券库存与已售计数';

CREATE TABLE `merchant_operator` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `role_code` VARCHAR(32) NOT NULL DEFAULT 'MERCHANT_OPERATOR',
  `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_operator_user_merchant` (`user_id`, `merchant_id`),
  KEY `idx_merchant_operator_user` (`user_id`),
  KEY `idx_merchant_operator_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家操作员与商户映射';

CREATE TABLE `user_coupon_claim` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `coupon_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `claim_type` VARCHAR(32) NOT NULL DEFAULT 'DIRECT',
  `status` VARCHAR(32) NOT NULL DEFAULT 'CLAIMED',
  `claimed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expire_at` DATETIME DEFAULT NULL,
  `used_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_coupon_claim_unique` (`coupon_id`, `user_id`, `id`),
  KEY `idx_user_coupon_claim_user_status` (`user_id`, `status`),
  KEY `idx_user_coupon_claim_coupon_status` (`coupon_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户领券记录';

CREATE TABLE `orders` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `coupon_id` BIGINT UNSIGNED NOT NULL,
  `claim_id` BIGINT UNSIGNED DEFAULT NULL,
  `source_type` VARCHAR(32) NOT NULL DEFAULT 'NORMAL',
  `status` VARCHAR(32) NOT NULL,
  `pay_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `pay_time` DATETIME DEFAULT NULL,
  `verify_code` VARCHAR(32) DEFAULT NULL,
  `verified_at` DATETIME DEFAULT NULL,
  `refund_reason` VARCHAR(255) DEFAULT NULL,
  `after_sale_status` VARCHAR(32) DEFAULT NULL,
  `after_sale_reason` VARCHAR(255) DEFAULT NULL,
  `after_sale_applied_at` DATETIME DEFAULT NULL,
  `after_sale_handled_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_status` (`user_id`, `status`),
  KEY `idx_merchant_status` (`merchant_id`, `status`),
  KEY `idx_verify_code` (`verify_code`),
  KEY `idx_orders_claim_id` (`claim_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

CREATE TABLE `flash_sale_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `task_no` VARCHAR(64) NOT NULL,
  `coupon_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `status` VARCHAR(32) NOT NULL,
  `failure_code` INT DEFAULT NULL,
  `failure_message` VARCHAR(255) DEFAULT NULL,
  `order_id` BIGINT UNSIGNED DEFAULT NULL,
  `request_no` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_flash_sale_task_no` (`task_no`),
  UNIQUE KEY `uk_flash_sale_coupon_user` (`coupon_id`, `user_id`),
  KEY `idx_flash_sale_task_status` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀异步下单任务';

CREATE TABLE `order_item` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT UNSIGNED NOT NULL,
  `coupon_snapshot_title` VARCHAR(128) NOT NULL,
  `origin_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `sale_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `quantity` INT NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';

CREATE TABLE `verification_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `operator_id` BIGINT UNSIGNED NOT NULL,
  `verify_code` VARCHAR(32) NOT NULL,
  `verify_result` VARCHAR(32) NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_verification_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单核销记录';

CREATE TABLE `review` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `score` TINYINT UNSIGNED NOT NULL,
  `content` TEXT,
  `like_count` INT NOT NULL DEFAULT 0,
  `status` VARCHAR(32) NOT NULL DEFAULT 'PUBLISHED',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_merchant_created_at` (`merchant_id`, `created_at`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评价';

CREATE TABLE `review_image` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `review_id` BIGINT UNSIGNED NOT NULL,
  `image_url` VARCHAR(255) NOT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_review_id` (`review_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论图片';

CREATE TABLE `favorite_merchant` (
  `user_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`, `merchant_id`),
  UNIQUE KEY `uk_user_merchant` (`user_id`, `merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏商户';

CREATE TABLE `message` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `message_type` VARCHAR(32) NOT NULL,
  `title` VARCHAR(128) NOT NULL,
  `content` TEXT NOT NULL,
  `is_read` TINYINT(1) NOT NULL DEFAULT 0,
  `biz_id` BIGINT UNSIGNED DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统、订单、活动、客服消息';

CREATE TABLE `message_read_cursor` (
  `user_id` BIGINT UNSIGNED NOT NULL,
  `social_read_at` DATETIME DEFAULT NULL,
  `order_read_at` DATETIME DEFAULT NULL,
  `system_read_at` DATETIME DEFAULT NULL,
  `customer_service_read_at` DATETIME DEFAULT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户消息读取游标';

CREATE TABLE `chat_session` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED DEFAULT NULL,
  `order_id` BIGINT UNSIGNED DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL,
  `source` VARCHAR(32) NOT NULL DEFAULT 'APP',
  `context_payload` JSON DEFAULT NULL,
  `transfer_status` VARCHAR(32) NOT NULL DEFAULT 'NONE',
  `transfer_reason` VARCHAR(255) DEFAULT NULL,
  `closed_reason` VARCHAR(255) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `closed_at` DATETIME DEFAULT NULL,
  `last_message_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_status` (`user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服会话主表';

CREATE TABLE `chat_message` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `session_id` BIGINT UNSIGNED NOT NULL,
  `sender_type` VARCHAR(32) NOT NULL,
  `message_type` VARCHAR(32) NOT NULL,
  `content` TEXT NOT NULL,
  `structured_payload` JSON DEFAULT NULL,
  `sender_id` BIGINT UNSIGNED DEFAULT NULL,
  `reply_status` VARCHAR(32) DEFAULT NULL,
  `tool_name` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session_created_at` (`session_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服会话消息';

CREATE TABLE `ai_tool_call_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `session_id` BIGINT UNSIGNED NOT NULL,
  `trace_id` VARCHAR(64) DEFAULT NULL,
  `tool_name` VARCHAR(64) NOT NULL,
  `request_payload` JSON DEFAULT NULL,
  `response_payload` JSON DEFAULT NULL,
  `call_status` VARCHAR(32) NOT NULL,
  `latency_ms` BIGINT DEFAULT NULL,
  `fallback_used` TINYINT(1) NOT NULL DEFAULT 0,
  `error_message` VARCHAR(255) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_tool_name` (`tool_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MCP Tool 调用日志';

CREATE TABLE `email_login_code` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(128) NOT NULL,
  `code` VARCHAR(16) NOT NULL,
  `status` VARCHAR(32) NOT NULL,
  `expire_at` DATETIME NOT NULL,
  `send_count` INT NOT NULL DEFAULT 1,
  `last_sent_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_email_created_at` (`email`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱登录验证码';

CREATE TABLE `user_refresh_token` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `token_hash` VARCHAR(128) NOT NULL,
  `device_type` VARCHAR(32) NOT NULL DEFAULT 'WEB',
  `expire_at` DATETIME NOT NULL,
  `revoked_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_token_hash` (`token_hash`),
  KEY `idx_user_expire` (`user_id`, `expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户刷新令牌';

CREATE TABLE `recent_browse` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `target_type` VARCHAR(32) NOT NULL,
  `target_id` BIGINT UNSIGNED NOT NULL,
  `merchant_id` BIGINT UNSIGNED DEFAULT NULL,
  `cover` VARCHAR(255) DEFAULT NULL,
  `title` VARCHAR(255) DEFAULT NULL,
  `browsed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_recent_browse_user_target` (`user_id`, `target_type`, `target_id`),
  KEY `idx_recent_browse_user_time` (`user_id`, `browsed_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户最近浏览记录';

CREATE TABLE `admin_growth_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `publish_note_growth` INT NOT NULL DEFAULT 20,
  `publish_guide_growth` INT NOT NULL DEFAULT 30,
  `checkin_growth` INT NOT NULL DEFAULT 15,
  `content_liked_growth` INT NOT NULL DEFAULT 5,
  `content_favorited_growth` INT NOT NULL DEFAULT 8,
  `badge_rule_summary` TEXT DEFAULT NULL,
  `updated_by` BIGINT UNSIGNED DEFAULT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长规则配置';

CREATE TABLE `admin_chat_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `faq_text` TEXT DEFAULT NULL,
  `sensitive_words` TEXT DEFAULT NULL,
  `tool_switches` JSON DEFAULT NULL,
  `human_transfer_enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `updated_by` BIGINT UNSIGNED DEFAULT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服配置';

ALTER TABLE `user`
  ADD CONSTRAINT `fk_user_default_city` FOREIGN KEY (`default_city_id`) REFERENCES `city` (`id`);
ALTER TABLE `district`
  ADD CONSTRAINT `fk_district_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`id`);
ALTER TABLE `merchant`
  ADD CONSTRAINT `fk_merchant_category` FOREIGN KEY (`category_id`) REFERENCES `merchant_category` (`id`),
  ADD CONSTRAINT `fk_merchant_district` FOREIGN KEY (`district_id`) REFERENCES `district` (`id`);
ALTER TABLE `merchant_tag_rel`
  ADD CONSTRAINT `fk_tag_rel_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`),
  ADD CONSTRAINT `fk_tag_rel_tag` FOREIGN KEY (`tag_id`) REFERENCES `merchant_tag` (`id`);
ALTER TABLE `coupon`
  ADD CONSTRAINT `fk_coupon_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `post`
  ADD CONSTRAINT `fk_post_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_post_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`id`),
  ADD CONSTRAINT `fk_post_district` FOREIGN KEY (`district_id`) REFERENCES `district` (`id`);
ALTER TABLE `post_media`
  ADD CONSTRAINT `fk_post_media_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`);
ALTER TABLE `post_topic_rel`
  ADD CONSTRAINT `fk_post_topic_rel_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`),
  ADD CONSTRAINT `fk_post_topic_rel_topic` FOREIGN KEY (`topic_id`) REFERENCES `post_topic` (`id`);
ALTER TABLE `post_merchant_rel`
  ADD CONSTRAINT `fk_post_merchant_rel_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`),
  ADD CONSTRAINT `fk_post_merchant_rel_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `post_comment`
  ADD CONSTRAINT `fk_post_comment_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`),
  ADD CONSTRAINT `fk_post_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `post_like`
  ADD CONSTRAINT `fk_post_like_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`),
  ADD CONSTRAINT `fk_post_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `post_favorite`
  ADD CONSTRAINT `fk_post_favorite_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`),
  ADD CONSTRAINT `fk_post_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `user_follow`
  ADD CONSTRAINT `fk_user_follow_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_user_follow_followed_user` FOREIGN KEY (`followed_user_id`) REFERENCES `user` (`id`);
ALTER TABLE `creator_profile`
  ADD CONSTRAINT `fk_creator_profile_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `user_growth`
  ADD CONSTRAINT `fk_user_growth_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `user_badge`
  ADD CONSTRAINT `fk_user_badge_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_user_badge_badge` FOREIGN KEY (`badge_id`) REFERENCES `badge_definition` (`id`);
ALTER TABLE `ranking_board`
  ADD CONSTRAINT `fk_ranking_board_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`id`),
  ADD CONSTRAINT `fk_ranking_board_category` FOREIGN KEY (`category_id`) REFERENCES `merchant_category` (`id`);
ALTER TABLE `ranking_board_item`
  ADD CONSTRAINT `fk_ranking_board_item_board` FOREIGN KEY (`board_id`) REFERENCES `ranking_board` (`id`),
  ADD CONSTRAINT `fk_ranking_board_item_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `coupon_stock`
  ADD CONSTRAINT `fk_coupon_stock_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`);
ALTER TABLE `merchant_operator`
  ADD CONSTRAINT `fk_merchant_operator_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_merchant_operator_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `user_coupon_claim`
  ADD CONSTRAINT `fk_user_coupon_claim_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`),
  ADD CONSTRAINT `fk_user_coupon_claim_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_user_coupon_claim_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `orders`
  ADD CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_orders_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`),
  ADD CONSTRAINT `fk_orders_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`),
  ADD CONSTRAINT `fk_orders_claim` FOREIGN KEY (`claim_id`) REFERENCES `user_coupon_claim` (`id`);
ALTER TABLE `flash_sale_task`
  ADD CONSTRAINT `fk_flash_sale_task_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`),
  ADD CONSTRAINT `fk_flash_sale_task_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_flash_sale_task_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `order_item`
  ADD CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`);
ALTER TABLE `verification_record`
  ADD CONSTRAINT `fk_verification_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  ADD CONSTRAINT `fk_verification_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `review`
  ADD CONSTRAINT `fk_review_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  ADD CONSTRAINT `fk_review_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`),
  ADD CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `review_image`
  ADD CONSTRAINT `fk_review_image_review` FOREIGN KEY (`review_id`) REFERENCES `review` (`id`);
ALTER TABLE `favorite_merchant`
  ADD CONSTRAINT `fk_favorite_merchant_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_favorite_merchant_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`);
ALTER TABLE `message`
  ADD CONSTRAINT `fk_message_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `message_read_cursor`
  ADD CONSTRAINT `fk_message_read_cursor_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `chat_session`
  ADD CONSTRAINT `fk_chat_session_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_chat_session_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`),
  ADD CONSTRAINT `fk_chat_session_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`);
ALTER TABLE `chat_message`
  ADD CONSTRAINT `fk_chat_message_session` FOREIGN KEY (`session_id`) REFERENCES `chat_session` (`id`);
ALTER TABLE `ai_tool_call_log`
  ADD CONSTRAINT `fk_ai_tool_call_log_session` FOREIGN KEY (`session_id`) REFERENCES `chat_session` (`id`);
ALTER TABLE `user_refresh_token`
  ADD CONSTRAINT `fk_user_refresh_token_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
ALTER TABLE `recent_browse`
  ADD CONSTRAINT `fk_recent_browse_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

SET FOREIGN_KEY_CHECKS = 1;
