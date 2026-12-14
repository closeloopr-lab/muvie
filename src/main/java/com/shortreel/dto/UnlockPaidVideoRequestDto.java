package com.shortreel.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Request body shape for POST /quint/order/paidVideo/unlock equivalent.
 * Field names match the researched client's UnlockPaidVideoRequest exactly
 * (confirmed by direct source inspection) — buyMode/paidType/paidWay are
 * integer enums whose real meaning we did NOT capture server-side (the
 * client only ever constructs these, it never documents what each integer
 * means) — see UnlockPaidVideoRequestDto's constants below for our own,
 * clearly-labeled-as-inferred guesses at their likely meaning, pending
 * confirmation. Treat those specific integer mappings as placeholders.
 */
public class UnlockPaidVideoRequestDto {

    /** Inferred, NOT confirmed server-side: guess at what each buyMode int likely represents. */
    public static final int BUY_MODE_SINGLE_EPISODE_INFERRED = 1;
    public static final int BUY_MODE_WHOLE_SERIES_INFERRED = 2;

    /** Inferred, NOT confirmed server-side. */
    public static final int PAID_TYPE_COINS_INFERRED = 1;
    public static final int PAID_TYPE_VIP_INFERRED = 2;
    public static final int PAID_TYPE_AD_REWARD_INFERRED = 3;

    @SerializedName("buyMode")
    private int buyMode;

    @SerializedName("category")
    private Integer category;

    @SerializedName("contentId")
    private String contentId;

    @SerializedName("episodeId")
    private String episodeId;

    @SerializedName("paidType")
    private int paidType;

    @SerializedName("paidWay")
    private int paidWay;

    @SerializedName("price")
    private long price;

    @SerializedName("userTriggerBuy")
    private boolean userTriggerBuy;

    public UnlockPaidVideoRequestDto() {
    }

    public int getBuyMode() { return buyMode; }
    public void setBuyMode(int buyMode) { this.buyMode = buyMode; }
    public Integer getCategory() { return category; }
    public void setCategory(Integer category) { this.category = category; }
    public String getContentId() { return contentId; }
    public void setContentId(String contentId) { this.contentId = contentId; }
    public String getEpisodeId() { return episodeId; }
    public void setEpisodeId(String episodeId) { this.episodeId = episodeId; }
    public int getPaidType() { return paidType; }
    public void setPaidType(int paidType) { this.paidType = paidType; }
    public int getPaidWay() { return paidWay; }
    public void setPaidWay(int paidWay) { this.paidWay = paidWay; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public boolean isUserTriggerBuy() { return userTriggerBuy; }
    public void setUserTriggerBuy(boolean userTriggerBuy) { this.userTriggerBuy = userTriggerBuy; }
}
