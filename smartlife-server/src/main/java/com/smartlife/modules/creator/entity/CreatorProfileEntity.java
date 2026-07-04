package com.smartlife.modules.creator.entity;

public class CreatorProfileEntity {
    private Long userId;
    private String bio;
    private String backgroundImage;
    private int level;
    private int growthValue;
    private int fansCount;
    private int followCount;
    private int likeReceivedCount;
    private String tasteProfileSummary;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getGrowthValue() {
        return growthValue;
    }

    public void setGrowthValue(int growthValue) {
        this.growthValue = growthValue;
    }

    public int getFansCount() {
        return fansCount;
    }

    public void setFansCount(int fansCount) {
        this.fansCount = fansCount;
    }

    public int getFollowCount() {
        return followCount;
    }

    public void setFollowCount(int followCount) {
        this.followCount = followCount;
    }

    public int getLikeReceivedCount() {
        return likeReceivedCount;
    }

    public void setLikeReceivedCount(int likeReceivedCount) {
        this.likeReceivedCount = likeReceivedCount;
    }

    public String getTasteProfileSummary() {
        return tasteProfileSummary;
    }

    public void setTasteProfileSummary(String tasteProfileSummary) {
        this.tasteProfileSummary = tasteProfileSummary;
    }
}
