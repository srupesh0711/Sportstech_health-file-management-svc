package com.sportstech.healthfile.controller.mobile;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.sportstech.healthfile.controller.dto.CreateUserGoalDTO;
import com.sportstech.healthfile.service.UserGoalService;
import com.sportstech.model.healthfile.UserGoal;

@RestController
@RequestMapping("/mobile/healthfile")
public class UserGoalController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private UserGoalService userGoalService;

	@GetMapping(value = { "/goal", "/goal/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<List<UserGoal>>> getUserGoalData() {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, userGoalService.getUserGoals());
	}

	@PostMapping(value = { "/goal", "/goal/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<List<UserGoal>>> createUserGoalData(
			@RequestBody CreateUserGoalDTO requestBody) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, userGoalService.createUserGoal(requestBody));
	}

}
