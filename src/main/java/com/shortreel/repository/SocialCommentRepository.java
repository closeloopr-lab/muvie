package com.shortreel.repository;

import com.shortreel.model.SocialComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SocialCommentRepository extends JpaRepository<SocialComment, Long> {
    List<SocialComment> findByTargetIdAndDeletedFalseOrderByCreatedAtDesc(String targetId);
    List<SocialComment> findByParentIdAndDeletedFalseOrderByCreatedAtAsc(Long parentId);
}
