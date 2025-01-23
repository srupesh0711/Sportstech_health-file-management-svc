package com.sportstech.healthfile.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserHeartMetricsOverviewDTO {

	private Long avgHeartRate;

	private Long avgHRV;

	private Long avgSleep;

	private Long totalSleepHours;

	private Long ecg;

}
