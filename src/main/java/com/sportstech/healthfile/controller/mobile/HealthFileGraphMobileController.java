package com.sportstech.healthfile.controller.mobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonView;
import com.sportstech.config.jsonview.Views;
import com.sportstech.config.language.SystemMessageHandler;
import com.sportstech.config.language.util.SystemMessageCodeConstants;
import com.sportstech.config.language.util.SystemMessageScopeConstants;
import com.sportstech.config.response.Response;
import com.sportstech.config.response.StandardResponseData;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.healthfile.controller.dto.UpdateGraphPreferredUnitRequestDTO;
import com.sportstech.healthfile.service.HealthFileGraphService;

@RestController
@RequestMapping("/mobile/healthfile/graph")
public class HealthFileGraphMobileController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private HealthFileGraphService healthFileGraphService;

	@GetMapping(value = { "", "/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<MetricsGraphResponseDTO>> getAllGoalMetrics(
			@RequestParam(value = "from", required = false) Long from, @RequestParam(value = "to", required = false) Long to,
			@RequestParam(value = "filter", required = true) String filter,
			@RequestParam(value = "metric", required = true) String metric) {

		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileGraphService.getMetricsGraph(from, to, filter, metric));

	}

	@GetMapping(value = { "/v1/sleep", "/v1/sleep/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<MetricsGraphResponseDTO>> getSleepGraph(
			@RequestParam(value = "from", required = false) Long from, @RequestParam(value = "to", required = false) Long to,
			@RequestParam(value = "filter", required = true) String filter,
			@RequestParam(value = "metric", required = true) String metric) {

		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileGraphService.getSleepGraph(from, to, filter, metric));

	}

	@PatchMapping(value = { "/preferred-unit", "/preferred-unit/" })
	public ResponseEntity<StandardResponseData<String>> updatePreferredUnit(
			@RequestBody UpdateGraphPreferredUnitRequestDTO request) {

		healthFileGraphService.updateGraphPreferredUnit(request);

		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, "Preferred Unit Updated");

	}

}
