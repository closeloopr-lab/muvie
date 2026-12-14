package com.shortreel.dto;

import java.util.List;

/** DTOs for the remaining /quint/behavior/app/* endpoints (playlists, reserve, ad-gating, config). This project's own design throughout. */
class BehaviorDtos {
}

class PlaylistDto {
    public Long id;
    public Long appUserId;
    public String name;
    public List<String> contentIds;
}

class ReserveStatusDto {
    public String targetId;
    public boolean reserved;
}

class EpisodeAdGateDto {
    public boolean gray; // "isGray" = ad experiment bucket, always false here (no ad-experiment system)
    public boolean adRequired;
}
