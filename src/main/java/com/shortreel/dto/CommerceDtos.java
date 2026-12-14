package com.shortreel.dto;

import java.util.List;

/**
 * DTOs for the remaining commerce/coin-economy endpoints. Field names
 * copied from the real client's CheckVideoPermissionRequest/Response,
 * UserRightsConfig, ShortDramaCoinCardExchangeRequest/Response, and
 * GoodsListBean (GoodsListBean's ~20 real fields are simplified to the
 * handful used here — this project has no real goods catalog).
 */
class CommerceDtos {
}

class CheckVideoPermissionRequestDto {
    public Integer category;
    public String contentId;
    public long episodeId; // real field is actually an episode numeric id, separate from episodeId-as-string used elsewhere in this project — kept as-is to match the real request shape
}

class CheckVideoPermissionResponseDto {
    public Integer paidMode;
    public Boolean viewable;
}

class UserRightsConfigDto {
    public List<String> rightsInterests = List.of();
    public boolean tvCastRightsClosed = true;
    public boolean tvHDRightsClosed = true;
    public Integer vipLevelId;
}

class CoinCardExchangeRequestDto {
    public long confirmedPrice;
}

class CoinCardExchangeResponseDto {
    public String status;
    public String cardStatus;
    public Long cardId;
    public Long coinCount;
    public Integer durationSeconds;
    public Long activatedTimestamp;
    public Long expireTimestamp;
}

class GoodsDto {
    public String goodsCode;
    public Integer goodsId;
    public String goodsName;
    public String currency;
    public String currencyCode;
    public String description;
}
