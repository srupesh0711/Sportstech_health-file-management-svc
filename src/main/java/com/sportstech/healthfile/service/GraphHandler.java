package com.sportstech.healthfile.service;

import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;

public interface GraphHandler {

	boolean supports(MetricsGraphRequestDTO data);

	MetricsGraphResponseDTO handleUpdate(MetricsGraphRequestDTO data);

}
