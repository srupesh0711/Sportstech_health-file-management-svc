package com.sportstech.healthfile.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.UserOtherMetrics;

@RepositoryRestResource(exported = false)
public interface UserOtherMetricsRepository extends SportstechRepository<UserOtherMetrics, Long> {

	@Query(value = "SELECT * FROM user_other_metrics WHERE user_id = :userId ORDER BY created_date ASC", nativeQuery = true)
	List<UserOtherMetrics> findByUser(Long userId);

	@Query(value = """
			SELECT
				*
			FROM
				user_other_metrics
			WHERE
				user_id = :userId
				AND other_metrics_enum_id = (SELECT id FROM other_metrics_enum WHERE value = :metric)
			""", nativeQuery = true)
	Optional<UserOtherMetrics> findByUserAndMetrics(Long userId, String metric);

	@Query(value = """
			SELECT
				preferred_unit
			FROM
				user_other_metrics
			WHERE
				user_id = :userId
				AND other_metrics_enum_id = (SELECT id FROM other_metrics_enum WHERE value = 'WEIGHT')
			""", nativeQuery = true)
	String getPreferredUnit(Long userId);

}
