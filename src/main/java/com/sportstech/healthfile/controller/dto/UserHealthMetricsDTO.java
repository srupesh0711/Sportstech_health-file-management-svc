package com.sportstech.healthfile.controller.dto;

import java.util.List;

import com.sportstech.model.healthfile.UserHealthMetrics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserHealthMetricsDTO {

	private List<UserHealthMetrics> userHealthMetrics;

	@Builder.Default
	private boolean wearablesConnected = false;

	private String deviceName;

}
