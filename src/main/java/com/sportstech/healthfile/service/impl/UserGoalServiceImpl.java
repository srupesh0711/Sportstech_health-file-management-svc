package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.CreateUserGoalDTO;
import com.sportstech.healthfile.repository.GoalRepository;
import com.sportstech.healthfile.repository.UserGoalRepository;
import com.sportstech.healthfile.service.UserGoalService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.UserGoal;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.library.healthfile.GoalEnum;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserGoalServiceImpl implements UserGoalService {

	@Autowired
	private UserGoalRepository userGoalRepository;

	@Autowired
	private GoalRepository goalRepository;

	@Autowired
	private MetricsUtil metricUtil;

	@Override
	public List<UserGoal> getUserGoals() {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		List<UserGoal> userGoals = metricUtil.getUserGoals(userId);
		return userGoals;
	}

	@Override
	public List<UserGoal> createUserGoal(CreateUserGoalDTO userGoalsData) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();

		List<UserGoal> userGoals = userGoalsData.getUserGoals().stream().map(goalData -> {
			Long goalId = goalData.getGoal().getId();
			Object targetValue = goalData.getTargetValue();

			if (!isNumeric(targetValue)) {
				throw new IllegalArgumentException("Target value must be a numeric value or number");
			}
			LocalTimeResponseDTO localTimeResponse = metricUtil.getLocalTime(Instant.now().getEpochSecond(),
					AuthUtil.getUserPrincipal().getTimeZone());
			LocalDateTime startOfDay = localTimeResponse.getLocalDateTime().toLocalDate().atStartOfDay();

			UserGoal existingUserGoal = userGoalRepository.findUserGoalByUserIdAndGoalId(userId, goalId, startOfDay);
			if (existingUserGoal == null) {
				GoalEnum goal = goalRepository.findById(goalId)
						.orElseThrow(() -> new RuntimeException("Goal with ID " + goalId + " not found"));

				existingUserGoal = UserGoal.builder().user(User.builder().id(userId).build()).goal(goal)
						.targetValue(targetValue).localDateTime(startOfDay).active(true).build();
			} else {
				existingUserGoal.setTargetValue(targetValue);
				existingUserGoal.setLocalDateTime(startOfDay);
			}

			userGoalRepository.save(existingUserGoal);
			return existingUserGoal;

		}).collect(Collectors.toList());

		return userGoals;
	}

	private boolean isNumeric(Object obj) {
		if (obj instanceof Number) {
			return true;
		}
		if (obj instanceof String) {
			String str = obj.toString();
			return str.matches("-?\\d+(\\.\\d+)?");
		}
		return false;
	}

}
