package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.HealthConnect;

public interface HealthConnectRepository extends SportstechRepository<HealthConnect, Long> {

	@Query(value = "SELECT * FROM health_connect WHERE user_id = :userId", nativeQuery = true)
	Optional<HealthConnect> findByUserId(@Param("userId") Long userId);

	@Query(value = "SELECT * FROM health_connect WHERE user_id = :userId AND status = :status", nativeQuery = true)
	Optional<HealthConnect> findByUserIdAndStatus(@Param("userId") Long userId, String status);

}
