package com.sportstech.healthfile.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.summarised.MonthlySummarisedHealthFileData;

public interface MonthlySummarisedHealthFileDataRepository
		extends SportstechRepository<MonthlySummarisedHealthFileData, Long> {

	//@formatter:off
	
	@Query(value = "SELECT \n"
			+ "	*\n"
			+ "FROM\n"
			+ "	monthly_summarised_health_file_data\n"
			+ "WHERE\n"
			+ "	user_id = :userId AND	\n"
			+ "	local_date_time BETWEEN CAST(:fromDate AS TIMESTAMP) AND CAST(:toDate AS TIMESTAMP)", nativeQuery = true)
	List<MonthlySummarisedHealthFileData> findByUserAndBetweenDate(@Param("userId") Long userId,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

}
