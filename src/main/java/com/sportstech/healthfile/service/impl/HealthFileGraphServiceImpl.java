package com.sportstech.healthfile.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import com.sportstech.config.dto.UserPrincipal;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.healthfile.controller.dto.UpdateGraphPreferredUnitRequestDTO;
import com.sportstech.healthfile.graph.handler.FilterGraphHandler;
import com.sportstech.healthfile.graph.handler.sleep.SleepFilterGraphHandler;
import com.sportstech.healthfile.repository.UserOtherMetricsRepository;
import com.sportstech.healthfile.service.HealthFileGraphService;
import com.sportstech.model.healthfile.UserOtherMetrics;

@Service
public class HealthFileGraphServiceImpl implements HealthFileGraphService {

	@Autowired
	private FilterGraphHandler filterGraphHandler;

	@Autowired
	private SleepFilterGraphHandler sleepFilterGraphHandler;

	@Autowired
	protected UserOtherMetricsRepository userOtherMetricsRepository;

	public MetricsGraphResponseDTO getMetricsGraph(Long from, Long to, String filter, String metric) {
		MetricsGraphRequestDTO requestDTO = MetricsGraphRequestDTO.builder().from(from).to(to).filter(filter).metric(metric)
				.build();
		return filterGraphHandler.handleUpdate(requestDTO);
	}

	public MetricsGraphResponseDTO getSleepGraph(Long from, Long to, String filter, String metric) {
		MetricsGraphRequestDTO requestDTO = MetricsGraphRequestDTO.builder().from(from).to(to).filter(filter).metric(metric)
				.build();
		return sleepFilterGraphHandler.handleUpdate(requestDTO);
	}

	@Override
	public void updateGraphPreferredUnit(UpdateGraphPreferredUnitRequestDTO request) {
		UserPrincipal userPrincipal = AuthUtil.getUserPrincipal();

		UserOtherMetrics userMetric = userOtherMetricsRepository
				.findByUserAndMetrics(userPrincipal.getUserId(), request.getMetric())
				.orElseThrow(() -> new ResourceNotFoundException("Metric not found"));

		if (StringUtils.isNotBlank(request.getPreferredUnit())) {

			userMetric.setPreferredUnit(request.getPreferredUnit());
			userOtherMetricsRepository.save(userMetric);

		}
	}

}
