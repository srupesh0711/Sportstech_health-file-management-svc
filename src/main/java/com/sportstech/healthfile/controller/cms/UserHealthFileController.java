package com.sportstech.healthfile.controller.cms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonView;
import com.sportstech.config.jsonview.Views;
import com.sportstech.config.language.SystemMessageHandler;
import com.sportstech.config.language.util.SystemMessageCodeConstants;
import com.sportstech.config.language.util.SystemMessageScopeConstants;
import com.sportstech.config.response.Response;
import com.sportstech.config.response.StandardResponseData;
import com.sportstech.healthfile.controller.dto.UserHealthFileConnectedDeviceDTO;
import com.sportstech.healthfile.service.UserHealthFileService;

@RestController
@RequestMapping("/healthfile")
public class UserHealthFileController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private UserHealthFileService userHealthFileService;

	@GetMapping(value = { "/user/{userId}", "/user/{userId}/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<UserHealthFileConnectedDeviceDTO>> getAllDeviceCategory(
			@PathVariable("userId") Long userId) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, userHealthFileService.getUserHealthFileConnectedDevice(userId));
	}

}
