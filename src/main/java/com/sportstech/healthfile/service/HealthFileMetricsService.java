package com.sportstech.healthfile.service;

import java.util.List;

import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;

public interface HealthFileMetricsService {

	List<HealthFileMetricsDTO> findDeviceMetrics(String platform, String deviceType, Long fromDate, Long toDate);

}
