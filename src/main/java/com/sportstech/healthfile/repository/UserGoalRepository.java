package com.sportstech.healthfile.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.UserGoal;

@RepositoryRestResource(exported = false)
public interface UserGoalRepository extends SportstechRepository<UserGoal, Long> {

	List<UserGoal> findUserGoalByUserId(Long userId);

	@Query(value = """
			SELECT
				*
			FROM
				user_goals
			WHERE
				user_id=:userId
				AND goal_enum_id=:goalId
				AND local_date_time = CAST(:localDateTime AS TIMESTAMP)
			ORDER BY created_date ASC
			""", nativeQuery = true)
	UserGoal findUserGoalByUserIdAndGoalId(@Param("userId") Long userId, @Param("goalId") Long goalId,
			@Param("localDateTime") LocalDateTime localDateTime);

	@Query(value = """
			SELECT
				*
			FROM
				user_goals
			WHERE
				local_date_time = CAST(:localDateTime AS TIMESTAMP)
				AND user_id = :userId
			ORDER BY created_date ASC
			""", nativeQuery = true)
	List<UserGoal> findByUserIdAndDate(@Param("userId") Long userId, @Param("localDateTime") LocalDateTime localDateTime);

	@Query(value = """
			SELECT
				local_date_time
			FROM
				user_goals
			WHERE
				user_id = :userId
			ORDER BY
				local_date_time DESC
			LIMIT 1
			""", nativeQuery = true)
	Optional<LocalDateTime> getLatestLocalDateTime(@Param("userId") Long userId);

	@Query(value = """
			SELECT
				SUM(CAST(value AS NUMERIC))
			FROM
				user_goals
			WHERE
				user_id = :userId
				AND goal_enum_id = :goalEnumId
				AND local_date_time BETWEEN CAST(:fromDate AS TIMESTAMP) AND CAST(:toDate AS TIMESTAMP)
			""", nativeQuery = true)
	Double getTotalGoalTargetBetweenRange(Long userId, Long goalEnumId, LocalDateTime fromDate, LocalDateTime toDate);

}
