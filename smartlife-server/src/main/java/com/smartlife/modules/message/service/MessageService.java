package com.smartlife.modules.message.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.message.dto.MessageActorResponse;
import com.smartlife.modules.message.dto.MessageListItemResponse;
import com.smartlife.modules.message.dto.MessageReadActionResponse;
import com.smartlife.modules.message.dto.MessageRecord;
import com.smartlife.modules.message.dto.SocialMessageRecord;
import com.smartlife.modules.message.dto.SocialMessageSummaryResponse;
import com.smartlife.modules.message.entity.MessageReadCursorEntity;
import com.smartlife.modules.message.mapper.MessageMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private static final String CATEGORY_SOCIAL = "SOCIAL";
    private static final String CATEGORY_ORDER = "ORDER";
    private static final String CATEGORY_SYSTEM = "SYSTEM";
    private static final String CATEGORY_CUSTOMER_SERVICE = "CUSTOMER_SERVICE";

    private final MessageMapper messageMapper;

    public MessageService(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    public SocialMessageSummaryResponse getSocialSummary(Long userId) {
        MessageReadCursorEntity cursor = ensureCursor(userId);
        LocalDateTime socialReadAt = cursor.getSocialReadAt();
        return new SocialMessageSummaryResponse(
                messageMapper.countSocialLikesSince(userId, socialReadAt),
                messageMapper.countSocialFavoritesSince(userId, socialReadAt),
                0,
                messageMapper.countSocialCommentsSince(userId, socialReadAt),
                messageMapper.countNewFollowersSince(userId, socialReadAt)
        );
    }

    public List<MessageListItemResponse> list(Long userId, String category, String subType, int pageNo, int pageSize) {
        int offset = Math.max(pageNo - 1, 0) * pageSize;
        if (CATEGORY_SOCIAL.equals(category)) {
            LocalDateTime socialReadAt = ensureCursor(userId).getSocialReadAt();
            return messageMapper.findSocialMessages(userId, subType, socialReadAt, offset, pageSize).stream()
                    .map(record -> new MessageListItemResponse(
                            record.sourceType() + "-" + record.sourceId(),
                            CATEGORY_SOCIAL,
                            record.sourceType(),
                            record.title(),
                            record.content(),
                            socialReadAt != null && parseDate(record.createdAt()).isBefore(socialReadAt.plusSeconds(1)),
                            record.createdAt(),
                            new MessageActorResponse(record.actorUserId(), record.actorNickname(), record.actorAvatar()),
                            record.cover(),
                            record.targetType(),
                            record.targetId(),
                            resolveActionText(record.sourceType())
                    ))
                    .toList();
        }

        String messageType = normalizePersistentCategory(category);
        return messageMapper.findPersistentMessages(userId, messageType, offset, pageSize).stream()
                .map(this::toPersistentMessageItem)
                .toList();
    }

    @Transactional
    public MessageReadActionResponse markRead(Long userId, Long messageId) {
        MessageRecord record = messageMapper.findMessageById(messageId);
        if (record == null || !userId.equals(record.userId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "消息不存在");
        }
        messageMapper.markMessageRead(messageId, userId);
        MessageReadCursorEntity cursor = ensureCursor(userId);
        LocalDateTime now = LocalDateTime.now();
        switch (record.messageType()) {
            case CATEGORY_ORDER -> cursor.setOrderReadAt(now);
            case CATEGORY_SYSTEM -> cursor.setSystemReadAt(now);
            case CATEGORY_CUSTOMER_SERVICE -> cursor.setCustomerServiceReadAt(now);
            default -> {
            }
        }
        messageMapper.updateReadCursor(cursor);
        return new MessageReadActionResponse(messageId, true);
    }

    @Transactional
    public void markCategoryRead(Long userId, String category) {
        MessageReadCursorEntity cursor = ensureCursor(userId);
        LocalDateTime now = LocalDateTime.now();
        switch (category) {
            case CATEGORY_SOCIAL -> cursor.setSocialReadAt(now);
            case CATEGORY_ORDER -> cursor.setOrderReadAt(now);
            case CATEGORY_SYSTEM -> cursor.setSystemReadAt(now);
            case CATEGORY_CUSTOMER_SERVICE -> cursor.setCustomerServiceReadAt(now);
            default -> throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "不支持的消息分类");
        }
        messageMapper.updateReadCursor(cursor);
    }

    private MessageListItemResponse toPersistentMessageItem(MessageRecord record) {
        return new MessageListItemResponse(
                String.valueOf(record.id()),
                record.messageType(),
                record.messageType(),
                record.title(),
                record.content(),
                record.isRead(),
                record.createdAt(),
                null,
                null,
                resolveTargetType(record.messageType()),
                record.bizId(),
                resolveActionText(record.messageType())
        );
    }

    private String normalizePersistentCategory(String category) {
        if (category == null || category.isBlank()) {
            return CATEGORY_SYSTEM;
        }
        return switch (category) {
            case CATEGORY_ORDER -> CATEGORY_ORDER;
            case CATEGORY_SYSTEM -> CATEGORY_SYSTEM;
            case CATEGORY_CUSTOMER_SERVICE -> CATEGORY_CUSTOMER_SERVICE;
            default -> throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "不支持的消息分类");
        };
    }

    private String resolveActionText(String subType) {
        return switch (subType) {
            case "LIKE", "POST_LIKE" -> "查看内容";
            case "FAVORITE", "POST_FAVORITE" -> "看看谁收藏了";
            case "COMMENT", "COMMENT_MENTION" -> "查看评论";
            case "FOLLOW", "NEW_FOLLOWER" -> "去看粉丝";
            case CATEGORY_ORDER -> "查看订单";
            case CATEGORY_CUSTOMER_SERVICE -> "查看会话";
            default -> "查看详情";
        };
    }

    private String resolveTargetType(String category) {
        return switch (category) {
            case CATEGORY_ORDER -> "ORDER";
            case CATEGORY_CUSTOMER_SERVICE -> "CHAT_SESSION";
            default -> "NOTICE";
        };
    }

    private MessageReadCursorEntity ensureCursor(Long userId) {
        MessageReadCursorEntity cursor = messageMapper.findReadCursor(userId);
        if (cursor != null) {
            return cursor;
        }
        MessageReadCursorEntity entity = new MessageReadCursorEntity();
        entity.setUserId(userId);
        messageMapper.insertReadCursor(entity);
        return messageMapper.findReadCursor(userId);
    }

    private LocalDateTime parseDate(String value) {
        return LocalDateTime.parse(value.replace(" ", "T"));
    }
}
