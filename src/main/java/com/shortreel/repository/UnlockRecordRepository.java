package com.shortreel.repository;

import com.shortreel.model.UnlockRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UnlockRecordRepository extends JpaRepository<UnlockRecord, Long> {
    Optional<UnlockRecord> findByUserIdAndEpisodeId(Long userId, Long episodeId);
    List<UnlockRecord> findByUserId(Long userId);
    boolean existsByUserIdAndEpisodeId(Long userId, Long episodeId);
}
