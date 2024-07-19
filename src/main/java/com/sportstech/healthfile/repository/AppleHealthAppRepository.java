package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.AppleHealthApp;

@RepositoryRestResource(exported = false)
public interface AppleHealthAppRepository extends SportstechRepository<AppleHealthApp, Long> {

	@Query(value = "SELECT * FROM apple_health_app WHERE user_id = :userId", nativeQuery = true)
	Optional<AppleHealthApp> findByUserId(@Param("userId") Long userId);

	@Query(value = "SELECT * FROM apple_health_app WHERE user_id = :userId AND status = :status", nativeQuery = true)
	Optional<AppleHealthApp> findByUserIdAndStatus(@Param("userId") Long userId, String status);

}
