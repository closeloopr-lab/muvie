package com.shortreel.repository;

import com.shortreel.model.UserSocialAction;
import com.shortreel.model.UserSocialAction.ActionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSocialActionRepository extends JpaRepository<UserSocialAction, Long> {
    List<UserSocialAction> findByAppUserIdAndActionType(Long appUserId, ActionType actionType);
    Optional<UserSocialAction> findByAppUserIdAndActionTypeAndTargetId(Long appUserId, ActionType actionType, String targetId);
    long countByAppUserIdAndActionType(Long appUserId, ActionType actionType);
    void deleteByAppUserIdAndActionTypeAndTargetId(Long appUserId, ActionType actionType, String targetId);
}
