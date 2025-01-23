package com.sportstech.healthfile.graph.handler;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.healthfile.service.GraphHandler;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FilterGraphHandler {

	@Autowired
	private List<GraphHandler> implementations;

	public MetricsGraphResponseDTO handleUpdate(MetricsGraphRequestDTO data) {
		MetricsGraphResponseDTO response = null;
		Optional<GraphHandler> implementation = implementations.stream().filter(impl -> impl.supports(data)).findFirst();
		if (implementation.isPresent()) {
			response = implementation.get().handleUpdate(data);
		}
		return response;
	}

}
