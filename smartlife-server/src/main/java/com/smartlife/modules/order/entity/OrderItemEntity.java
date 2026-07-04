package com.smartlife.modules.order.entity;

public class OrderItemEntity {
    private Long id;
    private Long orderId;
    private String couponSnapshotTitle;
    private double originPrice;
    private double salePrice;
    private int quantity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getCouponSnapshotTitle() {
        return couponSnapshotTitle;
    }

    public void setCouponSnapshotTitle(String couponSnapshotTitle) {
        this.couponSnapshotTitle = couponSnapshotTitle;
    }

    public double getOriginPrice() {
        return originPrice;
    }

    public void setOriginPrice(double originPrice) {
        this.originPrice = originPrice;
    }

    public double getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
