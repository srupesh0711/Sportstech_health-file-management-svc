package com.sportstech.healthfile.controller.mobile;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonView;
import com.sportstech.config.jsonview.Views;
import com.sportstech.config.language.SystemMessageHandler;
import com.sportstech.config.language.util.SystemMessageCodeConstants;
import com.sportstech.config.language.util.SystemMessageScopeConstants;
import com.sportstech.config.request.filter.SptRsql;
import com.sportstech.config.request.filter.SptRsqlArgs;
import com.sportstech.config.response.Response;
import com.sportstech.config.response.StandardResponseData;
import com.sportstech.healthfile.controller.dto.HealthAppConnectionDTO;
import com.sportstech.healthfile.service.HealthConnectService;
import com.sportstech.healthfile.service.HealthFileDataService;
import com.sportstech.model.healthfile.HealthConnect;
import com.sportstech.model.healthfile.HealthFileData;

@RestController
@RequestMapping("/mobile/health-connect")
public class HealthConnectMobileController {

	@Autowired
	private HealthConnectService healthConnectService;

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private HealthFileDataService healthFileDataService;

	@PostMapping(value = { "/connect", "/connect/" })
	ResponseEntity<StandardResponseData<String>> connectHealthConnect(@RequestBody HealthAppConnectionDTO req) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthConnectService.connectDevice(req));
	}

	@PostMapping(value = { "/disconnect", "/disconnect/" })
	ResponseEntity<StandardResponseData<String>> disconnectHealthConnect(@RequestBody HealthAppConnectionDTO req) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthConnectService.disconnectDevice(req));
	}

	@GetMapping(value = { "", "/" })
	@JsonView(value = { Views.Base.class })
	ResponseEntity<StandardResponseData<HealthConnect>> findHealthConnect() {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthConnectService.findHealtConnect());
	}

	@PatchMapping(value = { "/last-sync-out", "/last-sync-out/" })
	@JsonView(value = { Views.Base.class })
	ResponseEntity<StandardResponseData<HealthConnect>> updateLastSyncedHealthConnect(
			@RequestBody Map<String, Object> requestBody) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthConnectService.updateData(requestBody));
	}

	@GetMapping(value = { "/workouts", "/workouts/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<Page<HealthFileData>>> getAllWorkoutData(
			@SptRsql(HealthFileData.class) SptRsqlArgs args) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileDataService.findHealthFileDataFromHealthConnect(args));
	}

}
