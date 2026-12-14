package com.shortreel.dto;

import java.util.List;

/** Mirrors the real client's module_base/beans/WatchHistoryServerList.java — a single "historyList" field. */
public class WatchHistoryServerListDto {
    public List<MovieHistoryDto> historyList;

    public WatchHistoryServerListDto(List<MovieHistoryDto> historyList) {
        this.historyList = historyList;
    }
}
