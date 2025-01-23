package com.sportstech.healthfile.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserGoalDataDTO {

	private String displayName;

	private String displayUnit;

	private Object value;

	private Object targetValue;

	private String metricValue;

}
