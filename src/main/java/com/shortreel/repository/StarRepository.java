package com.shortreel.repository;

import com.shortreel.model.Star;
import org.springframework.data.jpa.repository.JpaRepository;

/** No admin CRUD controller yet (star management is phase 2) — repository exists so Star is queryable where needed. */
public interface StarRepository extends JpaRepository<Star, Long> {
}
