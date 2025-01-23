package com.sportstech.healthfile.service;

import java.util.List;

import com.sportstech.healthfile.controller.dto.CreateUserGoalDTO;
import com.sportstech.model.healthfile.UserGoal;

public interface UserGoalService {

	List<UserGoal> getUserGoals();

	List<UserGoal> createUserGoal(CreateUserGoalDTO requestBody);

}
