package com.shortreel.repository;

import com.shortreel.model.SocialFollow;
import com.shortreel.model.SocialFollow.TargetType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SocialFollowRepository extends JpaRepository<SocialFollow, Long> {
    Optional<SocialFollow> findByFollowerIdAndTargetTypeAndTargetId(Long followerId, TargetType targetType, Long targetId);
    List<SocialFollow> findByFollowerIdAndTargetType(Long followerId, TargetType targetType);
    List<SocialFollow> findByTargetTypeAndTargetId(TargetType targetType, Long targetId);
    void deleteByFollowerIdAndTargetTypeAndTargetId(Long followerId, TargetType targetType, Long targetId);
}
