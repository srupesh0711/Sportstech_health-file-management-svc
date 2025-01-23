package com.sportstech.healthfile.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.UserActivityMetrics;

@RepositoryRestResource(exported = false)
public interface UserActivityMetricsRepository extends SportstechRepository<UserActivityMetrics, Long> {

	@Query(value = "SELECT * FROM user_activity_metrics WHERE user_id = :userId ORDER BY created_date ASC", nativeQuery = true)
	List<UserActivityMetrics> findByUser(Long userId);

}
