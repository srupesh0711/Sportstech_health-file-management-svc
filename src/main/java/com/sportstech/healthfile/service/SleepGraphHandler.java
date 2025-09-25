package com.sportstech.healthfile.service;

import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;

public interface SleepGraphHandler {

	boolean supports(MetricsGraphRequestDTO data);

	MetricsGraphResponseDTO handleUpdate(MetricsGraphRequestDTO data);

}
