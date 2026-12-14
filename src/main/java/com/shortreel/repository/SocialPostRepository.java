package com.shortreel.repository;

import com.shortreel.model.SocialPost;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SocialPostRepository extends JpaRepository<SocialPost, Long> {
    List<SocialPost> findByAppUserIdOrderByCreatedAtDesc(Long appUserId);
}
