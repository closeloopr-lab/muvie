package com.shortreel.repository;

import com.shortreel.model.UserPlaylist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserPlaylistRepository extends JpaRepository<UserPlaylist, Long> {
    List<UserPlaylist> findByAppUserId(Long appUserId);
}
