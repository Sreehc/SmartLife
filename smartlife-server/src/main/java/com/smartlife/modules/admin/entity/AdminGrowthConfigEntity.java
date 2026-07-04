package com.smartlife.modules.admin.entity;

import java.time.LocalDateTime;

public class AdminGrowthConfigEntity {
    private Long id;
    private int publishNoteGrowth;
    private int publishGuideGrowth;
    private int checkinGrowth;
    private int contentLikedGrowth;
    private int contentFavoritedGrowth;
    private String badgeRuleSummary;
    private Long updatedBy;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getPublishNoteGrowth() { return publishNoteGrowth; }
    public void setPublishNoteGrowth(int publishNoteGrowth) { this.publishNoteGrowth = publishNoteGrowth; }
    public int getPublishGuideGrowth() { return publishGuideGrowth; }
    public void setPublishGuideGrowth(int publishGuideGrowth) { this.publishGuideGrowth = publishGuideGrowth; }
    public int getCheckinGrowth() { return checkinGrowth; }
    public void setCheckinGrowth(int checkinGrowth) { this.checkinGrowth = checkinGrowth; }
    public int getContentLikedGrowth() { return contentLikedGrowth; }
    public void setContentLikedGrowth(int contentLikedGrowth) { this.contentLikedGrowth = contentLikedGrowth; }
    public int getContentFavoritedGrowth() { return contentFavoritedGrowth; }
    public void setContentFavoritedGrowth(int contentFavoritedGrowth) { this.contentFavoritedGrowth = contentFavoritedGrowth; }
    public String getBadgeRuleSummary() { return badgeRuleSummary; }
    public void setBadgeRuleSummary(String badgeRuleSummary) { this.badgeRuleSummary = badgeRuleSummary; }
    public Long getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(Long updatedBy) { this.updatedBy = updatedBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
