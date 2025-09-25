package com.sportstech.healthfile.graph.handler.sleep;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.healthfile.service.SleepGraphHandler;

@Service
public class SleepFilterGraphHandler {

	@Autowired
	private List<SleepGraphHandler> implementations;

	public MetricsGraphResponseDTO handleUpdate(MetricsGraphRequestDTO data) {
		MetricsGraphResponseDTO response = null;
		Optional<SleepGraphHandler> implementation = implementations.stream().filter(impl -> impl.supports(data))
				.findFirst();
		if (implementation.isPresent()) {
			response = implementation.get().handleUpdate(data);
		}
		return response;
	}

}
