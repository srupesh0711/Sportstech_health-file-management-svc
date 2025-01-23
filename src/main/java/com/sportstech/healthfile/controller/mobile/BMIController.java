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
import com.sportstech.healthfile.service.BMIService;
import com.sportstech.model.healthfile.BMI;

@RestController
@RequestMapping("/mobile/healthfile/others")
public class BMIController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private BMIService bmiService;

	@PostMapping(value = { "/bmi", "/bmi/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<BMI>> createBMIData(@RequestBody BMI requestBody) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, bmiService.saveOrUpdateBMI(requestBody));
	}

}
