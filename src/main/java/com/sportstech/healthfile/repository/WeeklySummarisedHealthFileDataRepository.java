package com.sportstech.healthfile.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.summarised.WeeklySummarisedHealthFileData;

@RepositoryRestResource
public interface WeeklySummarisedHealthFileDataRepository
		extends SportstechRepository<WeeklySummarisedHealthFileData, Long> {

	// @formatter:off

	@Query(value = "SELECT \n"
			+ "    *\n"
			+ "FROM \n"
			+ "    weekly_summarised_health_file_data\n"
			+ "WHERE \n"
			+ "    user_id = :userId \n"
			+ "    AND local_date_time BETWEEN CAST(:fromDate AS TIMESTAMP) AND CAST(:toDate AS TIMESTAMP)\n"
			+ "", nativeQuery = true)
	List<WeeklySummarisedHealthFileData> findByUserAndBetweenDate(@Param("userId") Long userId,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

}
