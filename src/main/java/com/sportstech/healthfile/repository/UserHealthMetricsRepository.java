package com.sportstech.healthfile.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.UserHealthMetrics;

@RepositoryRestResource(exported = false)
public interface UserHealthMetricsRepository extends SportstechRepository<UserHealthMetrics, Long> {

	@Query(value = "SELECT * FROM user_health_metrics WHERE user_id = :userId ORDER BY created_date ASC", nativeQuery = true)
	List<UserHealthMetrics> findByUser(Long userId);

}
