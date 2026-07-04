package com.smartlife.modules.content.mapper;

import com.smartlife.modules.content.dto.ContentCardResponse;
import com.smartlife.modules.content.dto.ContentCommentRecord;
import com.smartlife.modules.content.dto.ContentDetailRecord;
import com.smartlife.modules.content.dto.ContentFeedRecord;
import com.smartlife.modules.content.dto.PostInteractionCountRecord;
import com.smartlife.modules.content.entity.PostCommentEntity;
import com.smartlife.modules.content.entity.PostEntity;
import com.smartlife.modules.content.entity.PostFavoriteEntity;
import com.smartlife.modules.content.entity.PostLikeEntity;
import com.smartlife.modules.content.entity.PostMediaEntity;
import com.smartlife.modules.content.entity.PostMerchantRelationEntity;
import com.smartlife.modules.content.entity.PostTopicRelationEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ContentMapper {

    List<ContentCardResponse> findFeedByCityId(
            @Param("cityId") Long cityId,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    List<ContentCardResponse> findByMerchantId(@Param("merchantId") Long merchantId);

    List<ContentFeedRecord> findPublishedFeed(
            @Param("cityId") Long cityId,
            @Param("districtId") Long districtId,
            @Param("authorId") Long authorId,
            @Param("postType") String postType,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    ContentDetailRecord findDetailById(@Param("postId") Long postId);

    List<PostMediaEntity> findMediaByPostId(@Param("postId") Long postId);

    List<String> findTopicsByPostId(@Param("postId") Long postId);

    List<Long> findTopicIdsByPostId(@Param("postId") Long postId);

    List<Long> findMerchantIdsByPostId(@Param("postId") Long postId);

    List<ContentCommentRecord> findCommentsByPostId(@Param("postId") Long postId);

    List<ContentFeedRecord> findRelatedPostsByCityId(
            @Param("cityId") Long cityId,
            @Param("excludePostId") Long excludePostId,
            @Param("limit") int limit
    );

    List<ContentFeedRecord> findPostsByAuthorId(
            @Param("authorId") Long authorId,
            @Param("status") String status,
            @Param("limit") int limit
    );

    List<ContentFeedRecord> findGuidesByAuthorId(
            @Param("authorId") Long authorId,
            @Param("status") String status,
            @Param("limit") int limit
    );

    List<Long> findPublishedRankingIdsByAuthorId(@Param("authorId") Long authorId);

    Integer hasUserLiked(@Param("postId") Long postId, @Param("userId") Long userId);

    Integer hasUserFavorited(@Param("postId") Long postId, @Param("userId") Long userId);

    Integer hasUserFollowedAuthor(@Param("authorId") Long authorId, @Param("userId") Long userId);

    PostLikeEntity findLike(@Param("postId") Long postId, @Param("userId") Long userId);

    int insertLike(PostLikeEntity entity);

    int deleteLike(@Param("id") Long id);

    PostFavoriteEntity findFavorite(@Param("postId") Long postId, @Param("userId") Long userId);

    int insertFavorite(PostFavoriteEntity entity);

    int deleteFavorite(@Param("id") Long id);

    int updateLikeCount(@Param("postId") Long postId, @Param("delta") int delta);

    int updateFavoriteCount(@Param("postId") Long postId, @Param("delta") int delta);

    int updateCommentCount(@Param("postId") Long postId, @Param("delta") int delta);

    int insertComment(PostCommentEntity entity);

    int insertPost(PostEntity entity);

    int updatePost(PostEntity entity);

    int deleteMediaByPostId(@Param("postId") Long postId);

    int insertMediaBatch(@Param("items") List<PostMediaEntity> items);

    int deleteTopicRelationsByPostId(@Param("postId") Long postId);

    int insertTopicRelations(@Param("items") List<PostTopicRelationEntity> items);

    int deleteMerchantRelationsByPostId(@Param("postId") Long postId);

    int insertMerchantRelations(@Param("items") List<PostMerchantRelationEntity> items);

    PostInteractionCountRecord countInteractionsByAuthorId(@Param("authorId") Long authorId);
}
