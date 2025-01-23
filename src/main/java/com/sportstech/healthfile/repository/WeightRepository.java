package com.sportstech.healthfile.repository;

import java.sql.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.Weight;

@RepositoryRestResource(exported = false)
public interface WeightRepository extends SportstechRepository<Weight, Long> {

	@Query(value = "SELECT * FROM weight WHERE CAST(recorded_date AS DATE) = :myDate AND user_id = :userId ORDER BY recorded_date DESC", nativeQuery = true)
	Optional<Weight> findByUserIdAndDate(@Param("myDate") Date date, @Param("userId") Long userId);

}
