package com.sportstech.healthfile.service;

import java.util.List;

import com.sportstech.healthfile.controller.dto.UserGoalRefreshDTO;
import com.sportstech.healthfile.controller.dto.UserHealthMetricsDTO;
import com.sportstech.model.healthfile.UserActivityMetrics;
import com.sportstech.model.healthfile.UserOtherMetrics;

public interface HealthFileMetricsService {

	UserGoalRefreshDTO getUserGoalMetrics();

	List<UserActivityMetrics> getUserActivityMetrics(Long from, Long to);

	UserHealthMetricsDTO getUserHealthMetrics(Long from, Long to);

	List<UserOtherMetrics> getUserOtherMetrics(Long from, Long to);

	void prepareUserMetricsAndGoals();

}
