package com.sportstech.healthfile.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;
import com.sportstech.model.healthfile.view.UserHealthFileView;

@RepositoryRestResource(exported = false)
public interface UserHealthFileViewRepository extends SportstechRepository<UserHealthFileView, Long> {

	@Query(value = "SELECT COALESCE(COUNT(*), 0) AS totalUsers, COALESCE(COUNT(CASE WHEN status = 'ACTIVE' THEN user_id  WHEN status = 'INACTIVE' AND COALESCE(disconnection_time, '9999-12-31') > to_timestamp(:toDate) THEN user_id \n"
			+ "		  END),0) AS activeUsers, COALESCE(COUNT(CASE \n"
			+ "		  WHEN status = 'INACTIVE' AND COALESCE(disconnection_time, '9999-12-31') < to_timestamp(:toDate) THEN user_id  END),0) AS inactiveUsers FROM (SELECT user_id, device_type, status, connection_time,disconnection_time ,\n"
			+ "			ROW_NUMBER() OVER (PARTITION BY user_id, device_type ORDER BY connection_time DESC) AS rn \n"
			+ "			FROM user_health_file_view WHERE\n"
			+ "			connection_time BETWEEN to_timestamp(:fromDate) AND to_timestamp(:toDate) AND device_type in (:deviceTypes) AND platform in (:platform))\n"
			+ "			AS ranked_connections WHERE rn = 1;", nativeQuery = true)
	List<HealthFileMetricsDTO> countOfConnectedDevices(List<String> platform, List<String> deviceTypes, Long fromDate,
			Long toDate);

	// @formatter:off
	@Query(value ="SELECT \n"
			+ "    COUNT(*) AS totalUsers,\n"
			+ "    device_type AS healthFileName,\n"
			+ "    COUNT(CASE \n"
			+ "    WHEN status = 'ACTIVE' THEN user_id \n"
			+ "    WHEN status = 'INACTIVE' AND COALESCE(disconnection_time, '9999-12-31') > to_timestamp(:toDate) THEN user_id \n"
			+ "    END) AS activeUsers,\n"
			+ "    COUNT(CASE \n"
			+ "    WHEN status = 'INACTIVE' AND COALESCE(disconnection_time, '9999-12-31') < to_timestamp(:toDate) THEN user_id \n"
			+ "    END) AS inactiveUsers\n"
			+ "FROM (\n"
			+ "    SELECT\n"
			+ "        user_id,\n"
			+ "        device_type,\n"
			+ "        status,\n"
			+ "        connection_time,\n"
			+ "        disconnection_time,\n"
			+ "        ROW_NUMBER() OVER (PARTITION BY user_id, device_type ORDER BY connection_time DESC) AS rn\n"
			+ "    FROM\n"
			+ "        user_health_file_view\n"
			+ "    WHERE\n"
			+ "    	connection_time BETWEEN to_timestamp(:fromDate) AND to_timestamp(:toDate)\n"
			+ ") AS ranked_connections\n"
			+ "WHERE\n"
			+ "    rn = 1\n"
			+ "GROUP BY\n"
			+ "	device_type;", nativeQuery = true)
	List<HealthFileMetricsDTO> findCountByDeviceType(Long fromDate,
			Long toDate);

}
