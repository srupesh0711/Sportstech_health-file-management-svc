package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.AppleWatch;

@RepositoryRestResource(exported = false)
public interface AppleWatchRepository extends SportstechRepository<AppleWatch, Long> {

	@Query(value = "SELECT * FROM apple_watch WHERE user_id = :userId and status = :status", nativeQuery = true)
	Optional<AppleWatch> findByUserIdAndStatus(@Param("userId") Long userId, String status);

	@Query(value = "SELECT * FROM apple_watch WHERE user_id = :userId ORDER BY connection_time DESC LIMIT 1", nativeQuery = true)
	Optional<AppleWatch> findByUserIdAndOrderBy(@Param("userId") Long userId);

}
