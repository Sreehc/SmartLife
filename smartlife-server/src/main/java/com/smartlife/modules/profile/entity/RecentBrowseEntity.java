package com.smartlife.modules.profile.entity;

import java.time.LocalDateTime;

public class RecentBrowseEntity {

    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private Long merchantId;
    private String cover;
    private String title;
    private LocalDateTime browsedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long merchantId) {
        this.merchantId = merchantId;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getBrowsedAt() {
        return browsedAt;
    }

    public void setBrowsedAt(LocalDateTime browsedAt) {
        this.browsedAt = browsedAt;
    }
}
