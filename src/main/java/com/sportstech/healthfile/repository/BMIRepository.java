package com.sportstech.healthfile.repository;

import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.BMI;

@RepositoryRestResource(exported = false)
public interface BMIRepository extends SportstechRepository<BMI, Long> {

	@Query(value = "SELECT * FROM BMI WHERE CAST(recorded_date AS DATE) = :myDate AND user_id = :userId ORDER BY recorded_date DESC", nativeQuery = true)
	Optional<BMI> findByUserIdAndDate(@Param("myDate") Date date, @Param("userId") Long userId);
	
	@Query(value = "SELECT * FROM BMI WHERE user_id = :userId ORDER BY recorded_date DESC", nativeQuery = true)
	Optional<BMI> findByUserId(@Param("userId") Long userId);

}
