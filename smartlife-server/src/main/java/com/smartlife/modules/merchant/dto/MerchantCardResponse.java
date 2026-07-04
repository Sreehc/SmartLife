package com.smartlife.modules.merchant.dto;

import java.util.List;

public class MerchantCardResponse {

    private Long id;
    private String name;
    private String cover;
    private double rating;
    private int saleCount;
    private double avgPrice;
    private String distanceText;
    private List<String> tags;
    private String couponBrief;

    public MerchantCardResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getSaleCount() {
        return saleCount;
    }

    public void setSaleCount(int saleCount) {
        this.saleCount = saleCount;
    }

    public double getAvgPrice() {
        return avgPrice;
    }

    public void setAvgPrice(double avgPrice) {
        this.avgPrice = avgPrice;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public void setDistanceText(String distanceText) {
        this.distanceText = distanceText;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getCouponBrief() {
        return couponBrief;
    }

    public void setCouponBrief(String couponBrief) {
        this.couponBrief = couponBrief;
    }
}
