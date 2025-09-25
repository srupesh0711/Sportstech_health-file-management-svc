package com.sportstech.healthfile.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.healthfile.controller.dto.SummarisedMetricsDTO;
import com.sportstech.model.healthfile.summarised.DailySummarisedHealthFileData;

@RepositoryRestResource(exported = false)
public interface DailySummarisedHealthFileDataRepository
		extends SportstechRepository<DailySummarisedHealthFileData, Long> {

	// @formatter:off

	@Query(value = "SELECT \n"
			+ "    SUM(duration) AS duration,\n"
			+ "    SUM(steps) AS steps,\n"
			+ "    SUM(calories) AS calories,\n"
			+ "    SUM(distance) AS distance,\n"
			+ "    ROUND(AVG(NULLIF(sleep, 0)), 2) AS sleep,\n"
			+ "    ROUND(AVG(NULLIF(heart_rate, 0)), 0) AS heartRate,\n"
			+ "    ROUND(AVG(NULLIF(heart_rate, 0)), 0) AS heartRate,\n"
			+ "    ROUND(AVG(NULLIF(heart_rate_variability, 0)), 0) AS heartRateVariability,\n"
			+ "    ROUND(AVG(NULLIF(resting_heart_rate, 0)), 0) AS restingHeartRate\n"
			+ "FROM \n"
			+ "    daily_summarised_health_file_data\n"
			+ "WHERE \n"
			+ "    local_date_time BETWEEN CAST(:fromDate AS TIMESTAMP) \n"
			+ "                        AND CAST(:toDate AS TIMESTAMP) \n"
			+ "    AND user_id = :userId", nativeQuery = true)
	SummarisedMetricsDTO findSummarisedBetweenDate(@Param("userId") Long userId,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query(value = "SELECT bmi \n"
			+ "FROM daily_summarised_health_file_data \n"
			+ "WHERE user_id = :userId AND bmi IS NOT NULL AND bmi != 0 \n"
			+ "ORDER BY local_date_time DESC \n"
			+ "LIMIT 1\n"
			+ "", nativeQuery = true)
	Optional<Long> getLatestBMI(@Param("userId") Long userId);

	@Query(value = "SELECT * \n"
			+ "FROM daily_summarised_health_file_data \n"
			+ "WHERE user_id = :userId AND weight IS NOT NULL AND weight != 0 \n"
			+ "ORDER BY local_date_time DESC \n"
			+ "LIMIT 1", nativeQuery = true)
	Optional<DailySummarisedHealthFileData> getLatestDailyData(@Param("userId") Long userId);

	@Query(value = "SELECT \n" + "    *\n" + "FROM \n" + "    daily_summarised_health_file_data\n" + "WHERE \n"
			+ "    local_date_time = CAST(:dateTime AS TIMESTAMP) \n" + "    AND user_id = :userId\n"
			+ "", nativeQuery = true)
	Optional<DailySummarisedHealthFileData> findByDateTime(@Param("userId") Long userId,
			@Param("dateTime") LocalDateTime dateTime);


	@Query(value = "SELECT \n"
			+ "    *\n"
			+ "FROM \n"
			+ "    daily_summarised_health_file_data\n"
			+ "WHERE \n"
			+ "    user_id = :userId \n"
			+ "    AND local_date_time BETWEEN CAST(:fromDate AS TIMESTAMP) AND CAST(:toDate AS TIMESTAMP)\n"
			+ "", nativeQuery = true)
	List<DailySummarisedHealthFileData> findByUserAndBetweenDate(@Param("userId") Long userId,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);
	
	@Query(value = "SELECT \n"
			+ "    AVG(NULLIF(duration, 0)) AS duration,\n"
			+ "    AVG(NULLIF(steps, 0)) AS steps,\n"
			+ "    AVG(NULLIF(calories, 0)) AS calories,\n"
			+ "    AVG(NULLIF(distance, 0)) AS distance,\n"
			+ "    AVG(NULLIF(sleep, 0)) AS sleep,\n"
			+ "    AVG(NULLIF(heart_rate, 0)) AS heartRate,\n"
			+ "    AVG(NULLIF(heart_rate_variability, 0)) AS heartRateVariability,\n"
			+ "    AVG(NULLIF(resting_heart_rate, 0)) AS restingHeartRate\n"
			+ "FROM \n"
			+ "    daily_summarised_health_file_data\n"
			+ "WHERE \n"
			+ "    local_date_time BETWEEN CAST(:fromDate AS TIMESTAMP) \n"
			+ "                        AND CAST(:toDate AS TIMESTAMP)\n"
			+ "    AND user_id = :userId\n"
			+ "", nativeQuery = true)
	SummarisedMetricsDTO findSummarisedAvgBetweenDate(@Param("userId") Long userId,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

}
