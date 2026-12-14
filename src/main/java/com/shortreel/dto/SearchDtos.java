package com.shortreel.dto;

import java.util.List;

/** DTOs for the search/discovery endpoints. This project's own design — real response shapes were never captured beyond path+verb for these. */
class SearchDtos {
}

class SearchResultDto {
    public List<AlbumItemDto> albums = List.of();
    public List<Object> stars = List.of();
    public List<Object> talks = List.of();
    public List<Object> users = List.of();
}

class LenovoSuggestionDto {
    public String keyword;
}
