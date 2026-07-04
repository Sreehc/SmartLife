package com.smartlife.modules.admin.entity;

import java.time.LocalDateTime;

public class AdminChatConfigEntity {
    private Long id;
    private String faqText;
    private String sensitiveWords;
    private String toolSwitches;
    private boolean humanTransferEnabled;
    private Long updatedBy;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFaqText() { return faqText; }
    public void setFaqText(String faqText) { this.faqText = faqText; }
    public String getSensitiveWords() { return sensitiveWords; }
    public void setSensitiveWords(String sensitiveWords) { this.sensitiveWords = sensitiveWords; }
    public String getToolSwitches() { return toolSwitches; }
    public void setToolSwitches(String toolSwitches) { this.toolSwitches = toolSwitches; }
    public boolean isHumanTransferEnabled() { return humanTransferEnabled; }
    public void setHumanTransferEnabled(boolean humanTransferEnabled) { this.humanTransferEnabled = humanTransferEnabled; }
    public Long getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(Long updatedBy) { this.updatedBy = updatedBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
