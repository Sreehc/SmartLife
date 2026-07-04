package com.smartlife.modules.message.mapper;

import com.smartlife.modules.message.dto.MessageRecord;
import com.smartlife.modules.message.dto.SocialMessageRecord;
import com.smartlife.modules.message.entity.MessageReadCursorEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MessageMapper {

    int countSocialLikesSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    int countSocialFavoritesSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    int countSocialCommentsSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    int countNewFollowersSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    List<SocialMessageRecord> findSocialMessages(
            @Param("userId") Long userId,
            @Param("subType") String subType,
            @Param("since") LocalDateTime since,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    List<MessageRecord> findPersistentMessages(
            @Param("userId") Long userId,
            @Param("messageType") String messageType,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    MessageRecord findMessageById(@Param("messageId") Long messageId);

    int markMessageRead(@Param("messageId") Long messageId, @Param("userId") Long userId);

    MessageReadCursorEntity findReadCursor(@Param("userId") Long userId);

    int insertReadCursor(MessageReadCursorEntity entity);

    int updateReadCursor(MessageReadCursorEntity entity);
}
