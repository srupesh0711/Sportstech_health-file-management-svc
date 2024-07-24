package com.sportstech.healthfile.controller.cms;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;
import com.sportstech.healthfile.controller.dto.UserConnectedDeviceDTO;
import com.sportstech.healthfile.service.HealthFileMetricsService;

@RestController
@RequestMapping("/healthfile/metrics")
public class HealthFileMetricsController {

	@Autowired
	private HealthFileMetricsService healthFileMetricService;

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@GetMapping(value = { "/count", "/count/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<List<HealthFileMetricsDTO>>> getConnectedDevices(
			@RequestParam(value = "platform", required = false) String platform,
			@RequestParam(value = "deviceType", required = false) String deviceType,
			@RequestParam(value = "fromDate", required = false) Long fromDate,
			@RequestParam(value = "toDate", required = false) Long toDate) {

		return Response.standard(
				systemMessageHandler.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL)
						.getBody(),
				HttpStatus.OK, healthFileMetricService.findDeviceMetrics(platform, deviceType, fromDate, toDate));

	}

	@GetMapping(value = { "/device/count", "/device/count/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<UserConnectedDeviceDTO>> getUserConnectedDevices(
			@RequestParam(value = "platform", required = false) String platform,
			@RequestParam(value = "deviceType", required = false) String deviceType,
			@RequestParam(value = "fromDate", required = false) Long fromDate,
			@RequestParam(value = "toDate", required = false) Long toDate) {

		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileMetricService.getUserConnectedDevice());

	}

}
