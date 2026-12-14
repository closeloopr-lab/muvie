package com.shortreel.repository;

import com.shortreel.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Explicit @Query required: the derived-query parser splits this method
    // name on the "Or" keyword (reading it as deviceOrAccountId -> "Device"
    // OR "AccountId", neither of which is a property), instead of matching
    // it to the single deviceOrAccountId field. This failed at startup with
    // "Could not create query for ... findByDeviceOrAccountId".
    @Query("SELECT u FROM AppUser u WHERE u.deviceOrAccountId = :deviceOrAccountId")
    Optional<AppUser> findByDeviceOrAccountId(@Param("deviceOrAccountId") String deviceOrAccountId);
}
