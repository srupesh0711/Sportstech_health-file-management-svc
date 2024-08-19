package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.garmin.Garmin;

@RepositoryRestResource(exported = false)
public interface GarminRepository extends SportstechRepository<Garmin, Long> {

	@Query(value = "SELECT * FROM garmin WHERE user_id = :userId ORDER BY connection_time DESC LIMIT 1", nativeQuery = true)
	Optional<Garmin> findByUserIdAndOrderBy(@Param("userId") Long userId);

}
