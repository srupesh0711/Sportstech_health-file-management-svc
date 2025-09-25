package com.sportstech.healthfile.service;

import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.healthfile.controller.dto.UpdateGraphPreferredUnitRequestDTO;

public interface HealthFileGraphService {

	MetricsGraphResponseDTO getMetricsGraph(Long from, Long to, String filter, String metric);

	MetricsGraphResponseDTO getSleepGraph(Long from, Long to, String filter, String metric);

	void updateGraphPreferredUnit(UpdateGraphPreferredUnitRequestDTO request);

}
