package com.sportstech.healthfile.controller.mobile;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonView;
import com.sportstech.config.dto.UserPrincipal;
import com.sportstech.config.jsonview.Views;
import com.sportstech.config.language.SystemMessageHandler;
import com.sportstech.config.language.util.SystemMessageCodeConstants;
import com.sportstech.config.language.util.SystemMessageScopeConstants;
import com.sportstech.config.response.Response;
import com.sportstech.config.response.StandardResponseData;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.UserGoalRefreshDTO;
import com.sportstech.healthfile.controller.dto.UserHealthMetricsDTO;
import com.sportstech.healthfile.service.HealthFileMetricsService;
import com.sportstech.model.healthfile.UserActivityMetrics;
import com.sportstech.model.healthfile.UserOtherMetrics;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/mobile/healthfile/user/metrics/")
public class HealthFileMetricsMobileController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private HealthFileMetricsService healthFileMetricsService;

	@Autowired
	private RedissonClient redissonClient;

	@PostMapping(value = { "/prepare", "/prepare/" })
	public ResponseEntity<StandardResponseData<String>> prepareMetricsAndGoals() {

		UserPrincipal userPrincipal = AuthUtil.getUserPrincipal();
		RLock lock = redissonClient.getFairLock("PrepareUserMetricsAndGoalsLock-" + userPrincipal.getUserId());
		try {
			lock.lock(3, TimeUnit.SECONDS);
			log.info("Acquired lock for user: {}", userPrincipal.getUserId());
			healthFileMetricsService.prepareUserMetricsAndGoals();
		} catch (Exception e) {
			log.error(String.format("Error Preparing Metrics and Goals for user %s", userPrincipal.getUserId()),
					e.getMessage());
		} finally {
			if (Objects.nonNull(lock) && lock.isLocked() && lock.isHeldByCurrentThread()) {
				lock.unlock();
				log.info("Released lock for user: {}", userPrincipal.getUserId());
			}
		}

		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, "Success");

	}

	@GetMapping(value = { "/goal", "/goal/" })
	@JsonView(Views.AppSummarized.class)
	public ResponseEntity<StandardResponseData<UserGoalRefreshDTO>> getAllGoalMetrics() {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileMetricsService.getUserGoalMetrics());
	}

	@GetMapping(value = { "/activity", "/activity/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<List<UserActivityMetrics>>> getAllActivityMetrics(
			@RequestParam(value = "from", required = false) Long from,
			@RequestParam(value = "to", required = false) Long to) {

		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileMetricsService.getUserActivityMetrics(from, to));
	}

	@GetMapping(value = { "/health", "/health/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<UserHealthMetricsDTO>> getHealthMetrics(
			@RequestParam(value = "from", required = false) Long from,
			@RequestParam(value = "to", required = false) Long to) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileMetricsService.getUserHealthMetrics(from, to));
	}

	@GetMapping(value = { "/others", "/others/" })
	@JsonView(Views.Base.class)
	public ResponseEntity<StandardResponseData<List<UserOtherMetrics>>> getOtherMetrics(
			@RequestParam(value = "from", required = false) Long from,
			@RequestParam(value = "to", required = false) Long to) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, healthFileMetricsService.getUserOtherMetrics(from, to));
	}

}
