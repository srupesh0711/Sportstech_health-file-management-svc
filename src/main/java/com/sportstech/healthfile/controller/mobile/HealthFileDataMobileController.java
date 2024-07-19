package com.sportstech.healthfile.controller.mobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.sportstech.healthfile.service.HealthFileDataService;
import com.sportstech.model.healthfile.HealthFileData;

@RestController
@RequestMapping("/mobile/healthfile")
public class HealthFileDataMobileController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private HealthFileDataService healthFileDataService;

	@GetMapping(value = { "/sync/flagship", "/sync/flagship/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<Page<HealthFileData>>> getAllFlagshipData(
			@SptRsql(HealthFileData.class) SptRsqlArgs args) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileDataService.find(args));
	}

}
