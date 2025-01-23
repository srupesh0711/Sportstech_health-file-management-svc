package com.sportstech.healthfile.controller.dto;

public interface SummarisedMetricsDTO {

	Long getDuration();

	Long getSteps();

	Double getCalories();

	Double getDistance();

	Double getHeartRate();

	Double getHeartRateVariability();

	Double getRestingHeartRate();

	Long getSleep();

	Double getBMI();

	Double getWeight();

}
