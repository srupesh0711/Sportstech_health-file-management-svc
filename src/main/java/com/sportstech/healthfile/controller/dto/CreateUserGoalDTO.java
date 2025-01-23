package com.sportstech.healthfile.controller.dto;

import java.util.List;

import com.sportstech.model.healthfile.UserGoal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserGoalDTO {

	List<UserGoal> userGoals;

}
