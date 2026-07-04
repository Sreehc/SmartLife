package com.smartlife.modules.chat.mapper;

import com.smartlife.modules.chat.dto.ChatMessageRecord;
import com.smartlife.modules.chat.dto.ChatSessionRecord;
import com.smartlife.modules.chat.entity.AiToolCallLogEntity;
import com.smartlife.modules.chat.entity.ChatMessageEntity;
import com.smartlife.modules.chat.entity.ChatSessionEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChatMapper {

    int insertSession(ChatSessionEntity entity);

    ChatSessionRecord findSessionById(@Param("sessionId") Long sessionId);

    List<ChatMessageRecord> findMessagesBySessionId(@Param("sessionId") Long sessionId);

    int insertMessage(ChatMessageEntity entity);

    int updateSessionTransfer(
            @Param("sessionId") Long sessionId,
            @Param("status") String status,
            @Param("transferStatus") String transferStatus,
            @Param("transferReason") String transferReason,
            @Param("lastMessageAt") LocalDateTime lastMessageAt
    );

    int closeSession(
            @Param("sessionId") Long sessionId,
            @Param("status") String status,
            @Param("closedReason") String closedReason,
            @Param("closedAt") LocalDateTime closedAt
    );

    int updateLastMessageAt(@Param("sessionId") Long sessionId, @Param("lastMessageAt") LocalDateTime lastMessageAt);

    int insertToolCallLog(AiToolCallLogEntity entity);

    int insertCustomerServiceMessage(
            @Param("userId") Long userId,
            @Param("title") String title,
            @Param("content") String content,
            @Param("bizId") Long bizId
    );
}
