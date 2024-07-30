package com.sportstech.healthfile.service;

import java.util.List;

import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;

public interface HealthFileDashboardService {

	List<HealthFileMetricsDTO> findDeviceMetrics(Long fromDate, Long toDate);

}
