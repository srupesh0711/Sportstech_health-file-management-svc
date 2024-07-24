package com.sportstech.healthfile.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.healthfile.controller.dto.ActiveConnectedDeviceDTO;
import com.sportstech.model.healthfile.UserHealthFileDevice;

@RepositoryRestResource(exported = false)
public interface UserHealthFileDeviceRepository extends SportstechRepository<UserHealthFileDevice, Long> {

	@Query(value = "SELECT * FROM user_health_file_Device WHERE user_id = :userId", nativeQuery = true)
	Optional<UserHealthFileDevice> findByUserId(@Param("userId") Long userId);

	@Query(value = "SELECT count(*) AS activeCount,device_name AS deviceName FROM user_health_file_device WHERE device_connected = true GROUP BY device_name ;", nativeQuery = true)
	List<ActiveConnectedDeviceDTO> findActiveDevice();

}
