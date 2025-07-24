package com.sportstech.healthfile.controller.mobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.sportstech.healthfile.service.UserHealthFileSyncService;
import com.sportstech.model.healthfile.UserHealthFileSync;
import com.sportstech.model.healthfile.dto.UserHealthSyncRequestDTO;

@RestController
@RequestMapping("/mobile/healthfile")
public class UserHealthFileSyncMobileController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private UserHealthFileSyncService userHealthFileSyncService;

	@PostMapping(value = { "/sync/initiate", "/sync/initiate/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<UserHealthFileSync>> createUserGoalData() {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, userHealthFileSyncService.inititateSync());
	}

	// test
	@PostMapping(value = { "/sync/get-detail", "/sync/get-detail/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<Object>> createUserGoalData(
			@RequestBody UserHealthSyncRequestDTO request) {
		userHealthFileSyncService.readTempStorage(request.getUserId(), request.getDates(), request.getSources());
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, "ok");
	}

	// test
	@PostMapping(value = { "/sync/delete", "/sync/delete" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<Object>> deleteUserGoalData(
			@RequestBody UserHealthSyncRequestDTO request) {
		userHealthFileSyncService.clearTempStorage(request.getUserId(), request.getDates(), request.getSources());
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, "ok");
	}

}
