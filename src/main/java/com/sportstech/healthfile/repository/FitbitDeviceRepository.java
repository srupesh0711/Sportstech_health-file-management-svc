package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.fitbit.FitbitDevice;

@RepositoryRestResource(exported = false)
public interface FitbitDeviceRepository extends SportstechRepository<FitbitDevice, Long> {

	@Query(value = "SELECT * FROM fitbit_device WHERE user_id = :userId", nativeQuery = true)
	Optional<FitbitDevice> findByUserId(@Param("userId") Long userId);

	@Query(value = "SELECT * FROM fitbit_device WHERE fitbit_user_id = :fitbitUserId", nativeQuery = true)
	Optional<FitbitDevice> findByFitbitUserId(@Param("fitbitUserId") String fitbitUserId);

	// TODO: FindUserByIdandStatus

	@Query(value = "SELECT * FROM fitbit_device WHERE fitbit_user_id = :fitbitUserId AND status = :status", nativeQuery = true)
	Optional<FitbitDevice> findByFitbitUserIdAndStatus(@Param("fitbitUserId") String fitbitUserId,
			@Param("status") String status);

	@Query(value = "SELECT * FROM fitbit_device WHERE user_id = :userId AND status = :status", nativeQuery = true)
	Optional<FitbitDevice> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

	@Query(value = "SELECT * FROM fitbit_device WHERE user_id = :userId ORDER BY connection_time DESC LIMIT 1", nativeQuery = true)
	Optional<FitbitDevice> findByUserIdAndOrderBy(@Param("userId") Long userId);

}
