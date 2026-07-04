package com.smartlife.modules.message.entity;

import java.time.LocalDateTime;

public class MessageReadCursorEntity {

    private Long userId;
    private LocalDateTime socialReadAt;
    private LocalDateTime orderReadAt;
    private LocalDateTime systemReadAt;
    private LocalDateTime customerServiceReadAt;
    private LocalDateTime updatedAt;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getSocialReadAt() {
        return socialReadAt;
    }

    public void setSocialReadAt(LocalDateTime socialReadAt) {
        this.socialReadAt = socialReadAt;
    }

    public LocalDateTime getOrderReadAt() {
        return orderReadAt;
    }

    public void setOrderReadAt(LocalDateTime orderReadAt) {
        this.orderReadAt = orderReadAt;
    }

    public LocalDateTime getSystemReadAt() {
        return systemReadAt;
    }

    public void setSystemReadAt(LocalDateTime systemReadAt) {
        this.systemReadAt = systemReadAt;
    }

    public LocalDateTime getCustomerServiceReadAt() {
        return customerServiceReadAt;
    }

    public void setCustomerServiceReadAt(LocalDateTime customerServiceReadAt) {
        this.customerServiceReadAt = customerServiceReadAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
