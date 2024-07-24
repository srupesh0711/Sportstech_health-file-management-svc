package com.sportstech.healthfile.service;

import java.util.List;

import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;
import com.sportstech.healthfile.controller.dto.UserConnectedDeviceDTO;

public interface HealthFileMetricsService {

	List<HealthFileMetricsDTO> findDeviceMetrics(String platform, String deviceType, Long fromDate, Long toDate);

	UserConnectedDeviceDTO getUserConnectedDevice();

}
