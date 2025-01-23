package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.UserHealthFileSync;

@RepositoryRestResource(exported = false)
public interface UserHealthFileSyncRepository extends SportstechRepository<UserHealthFileSync, Long> {

	@Query(value = "SELECT * FROM user_health_file_sync WHERE user_id = :userId", nativeQuery = true)
	Optional<UserHealthFileSync> findByUserId(@Param("userId") Long userId);

}
