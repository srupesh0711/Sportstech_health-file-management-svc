package com.sportstech.healthfile.controller.mobile;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.sportstech.config.response.Response;
import com.sportstech.config.response.StandardResponseData;
import com.sportstech.healthfile.controller.dto.HealthAppConnectionDTO;
import com.sportstech.healthfile.service.AppleHealthAppService;
import com.sportstech.model.healthfile.AppleHealthApp;

@RestController
@RequestMapping("/mobile/healthapp")
public class AppleHealthAppMobileController {

	@Autowired
	private AppleHealthAppService appleHealthAppService;

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@PostMapping(value = { "/connect", "/connect/" })
	ResponseEntity<StandardResponseData<String>> connectHealthApp(@RequestBody HealthAppConnectionDTO req) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, appleHealthAppService.connectDevice(req));
	}

	@PostMapping(value = { "/disconnect", "/disconnect/" })
	ResponseEntity<StandardResponseData<String>> disconnectHealthApp(@RequestBody HealthAppConnectionDTO req) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, appleHealthAppService.disconnectDevice(req));
	}

	@PostMapping(value = { "/deactivate", "/deactivate/" })
	ResponseEntity<StandardResponseData<String>> deactivateHealthApp(@RequestBody HealthAppConnectionDTO req) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, appleHealthAppService.disconnectDevice(req));
	}

	@GetMapping(value = { "", "/" })
	@JsonView(value = { Views.Base.class })
	ResponseEntity<StandardResponseData<AppleHealthApp>> findHealthApp() {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, appleHealthAppService.findHealthApp());
	}

	@PatchMapping(value = { "", "/" })
	@JsonView(value = { Views.Base.class })
	ResponseEntity<StandardResponseData<AppleHealthApp>> updateLastSynced(@RequestBody Map<String, Object> requestBody) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, appleHealthAppService.updateData(requestBody));
	}

}
