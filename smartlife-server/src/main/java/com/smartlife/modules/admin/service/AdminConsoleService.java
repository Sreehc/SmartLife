package com.smartlife.modules.admin.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.admin.dto.AdminChatConfigRequest;
import com.smartlife.modules.admin.dto.AdminChatConfigResponse;
import com.smartlife.modules.admin.dto.AdminConfigActionResponse;
import com.smartlife.modules.admin.dto.AdminCouponItemResponse;
import com.smartlife.modules.admin.dto.AdminCouponStatusRequest;
import com.smartlife.modules.admin.dto.AdminGrowthConfigRequest;
import com.smartlife.modules.admin.dto.AdminGrowthConfigResponse;
import com.smartlife.modules.admin.dto.AdminPostAuditRequest;
import com.smartlife.modules.admin.dto.AdminPostReviewItemResponse;
import com.smartlife.modules.admin.dto.AdminRankingConfigItemResponse;
import com.smartlife.modules.admin.dto.AdminRankingUpdateRequest;
import com.smartlife.modules.admin.dto.AdminReviewAuditItemResponse;
import com.smartlife.modules.admin.dto.AdminUserItemResponse;
import com.smartlife.modules.admin.entity.AdminChatConfigEntity;
import com.smartlife.modules.admin.entity.AdminGrowthConfigEntity;
import com.smartlife.modules.admin.mapper.AdminMapper;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminConsoleService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AdminMapper adminMapper;
    private final ObjectMapper objectMapper;

    public AdminConsoleService(AdminMapper adminMapper, ObjectMapper objectMapper) {
        this.adminMapper = adminMapper;
        this.objectMapper = objectMapper;
    }

    public List<AdminUserItemResponse> listUsers(Long adminUserId) {
        requireAdmin(adminUserId);
        return adminMapper.findUsers();
    }

    public List<AdminCouponItemResponse> listCoupons(Long adminUserId) {
        requireAdmin(adminUserId);
        return adminMapper.findCoupons();
    }

    @Transactional
    public AdminConfigActionResponse updateCouponStatus(Long adminUserId, Long couponId, AdminCouponStatusRequest request) {
        requireAdmin(adminUserId);
        adminMapper.updateCouponStatus(couponId, request.status());
        return new AdminConfigActionResponse("COUPON", couponId, request.status(), "活动状态已更新");
    }

    public List<AdminReviewAuditItemResponse> listReviews(Long adminUserId) {
        requireAdmin(adminUserId);
        return adminMapper.findReviews();
    }

    @Transactional
    public AdminConfigActionResponse auditReview(Long adminUserId, Long reviewId, AdminPostAuditRequest request) {
        requireAdmin(adminUserId);
        adminMapper.updateReviewStatus(reviewId, request.status());
        return new AdminConfigActionResponse("REVIEW", reviewId, request.status(), "评论审核状态已更新");
    }

    public List<AdminPostReviewItemResponse> listPosts(Long adminUserId) {
        requireAdmin(adminUserId);
        return adminMapper.findPostsForAudit();
    }

    @Transactional
    public AdminConfigActionResponse auditPost(Long adminUserId, Long postId, AdminPostAuditRequest request) {
        requireAdmin(adminUserId);
        adminMapper.updatePostStatus(postId, request.status());
        return new AdminConfigActionResponse("POST", postId, request.status(), "内容审核状态已更新");
    }

    public List<AdminRankingConfigItemResponse> listRankings(Long adminUserId) {
        requireAdmin(adminUserId);
        return adminMapper.findRankings();
    }

    @Transactional
    public AdminConfigActionResponse updateRanking(Long adminUserId, Long boardId, AdminRankingUpdateRequest request) {
        requireAdmin(adminUserId);
        adminMapper.updateRanking(boardId, request.title(), request.summary(), request.status());
        return new AdminConfigActionResponse("RANKING", boardId, request.status(), "榜单配置已更新");
    }

    public AdminGrowthConfigResponse getGrowthConfig(Long adminUserId) {
        requireAdmin(adminUserId);
        AdminGrowthConfigEntity entity = adminMapper.findGrowthConfig();
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "成长规则不存在");
        }
        return new AdminGrowthConfigResponse(
                entity.getPublishNoteGrowth(),
                entity.getPublishGuideGrowth(),
                entity.getCheckinGrowth(),
                entity.getContentLikedGrowth(),
                entity.getContentFavoritedGrowth(),
                entity.getBadgeRuleSummary(),
                entity.getUpdatedAt() == null ? null : entity.getUpdatedAt().format(FORMATTER)
        );
    }

    @Transactional
    public AdminGrowthConfigResponse updateGrowthConfig(Long adminUserId, AdminGrowthConfigRequest request) {
        requireAdmin(adminUserId);
        AdminGrowthConfigEntity entity = adminMapper.findGrowthConfig();
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "成长规则不存在");
        }
        entity.setPublishNoteGrowth(request.publishNoteGrowth());
        entity.setPublishGuideGrowth(request.publishGuideGrowth());
        entity.setCheckinGrowth(request.checkinGrowth());
        entity.setContentLikedGrowth(request.contentLikedGrowth());
        entity.setContentFavoritedGrowth(request.contentFavoritedGrowth());
        entity.setBadgeRuleSummary(request.badgeRuleSummary());
        entity.setUpdatedBy(adminUserId);
        adminMapper.updateGrowthConfig(entity);
        return getGrowthConfig(adminUserId);
    }

    public AdminChatConfigResponse getChatConfig(Long adminUserId) {
        requireAdmin(adminUserId);
        AdminChatConfigEntity entity = adminMapper.findChatConfig();
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "客服配置不存在");
        }
        return new AdminChatConfigResponse(
                entity.getFaqText(),
                entity.getSensitiveWords(),
                readToolSwitches(entity.getToolSwitches()),
                entity.isHumanTransferEnabled(),
                entity.getUpdatedAt() == null ? null : entity.getUpdatedAt().format(FORMATTER)
        );
    }

    @Transactional
    public AdminChatConfigResponse updateChatConfig(Long adminUserId, AdminChatConfigRequest request) {
        requireAdmin(adminUserId);
        AdminChatConfigEntity entity = adminMapper.findChatConfig();
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "客服配置不存在");
        }
        entity.setFaqText(request.faqText());
        entity.setSensitiveWords(request.sensitiveWords());
        entity.setToolSwitches(writeJson(request.toolSwitches()));
        entity.setHumanTransferEnabled(request.humanTransferEnabled());
        entity.setUpdatedBy(adminUserId);
        adminMapper.updateChatConfig(entity);
        return getChatConfig(adminUserId);
    }

    private void requireAdmin(Long userId) {
        if (adminMapper.findActiveAdminByUserId(userId) == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前账号无运营后台权限");
        }
    }

    private Map<String, Boolean> readToolSwitches(String payload) {
        if (payload == null || payload.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(payload, new TypeReference<Map<String, Boolean>>() {
            });
        } catch (JsonProcessingException exception) {
            return Map.of();
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "配置序列化失败");
        }
    }
}
