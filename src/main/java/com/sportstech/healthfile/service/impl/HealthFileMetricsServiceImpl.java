package com.sportstech.healthfile.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.sportstech.config.dto.UserPrincipal;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.SummarisedMetricsDTO;
import com.sportstech.healthfile.controller.dto.UserGoalDataDTO;
import com.sportstech.healthfile.controller.dto.UserGoalRefreshDTO;
import com.sportstech.healthfile.controller.dto.UserHealthMetricsDTO;
import com.sportstech.healthfile.repository.ActivityMetricsEnumRepository;
import com.sportstech.healthfile.repository.AppleHealthAppRepository;
import com.sportstech.healthfile.repository.DailySummarisedHealthFileDataRepository;
import com.sportstech.healthfile.repository.HealthConnectRepository;
import com.sportstech.healthfile.repository.HealthMetricsEnumRepository;
import com.sportstech.healthfile.repository.OtherMetricsRepository;
import com.sportstech.healthfile.repository.UserActivityMetricsRepository;
import com.sportstech.healthfile.repository.UserHealthFileDeviceRepository;
import com.sportstech.healthfile.repository.UserHealthFileSyncRepository;
import com.sportstech.healthfile.repository.UserHealthMetricsRepository;
import com.sportstech.healthfile.repository.UserOtherMetricsRepository;
import com.sportstech.healthfile.service.HealthFileMetricsService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.AppleHealthApp;
import com.sportstech.model.healthfile.HealthConnect;
import com.sportstech.model.healthfile.UserActivityMetrics;
import com.sportstech.model.healthfile.UserGoal;
import com.sportstech.model.healthfile.UserHealthFileDevice;
import com.sportstech.model.healthfile.UserHealthFileSync;
import com.sportstech.model.healthfile.UserHealthMetrics;
import com.sportstech.model.healthfile.UserOtherMetrics;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.summarised.DailySummarisedHealthFileData;
import com.sportstech.model.library.healthfile.ActivityMetricsEnum;
import com.sportstech.model.library.healthfile.HealthMetricsEnum;
import com.sportstech.model.library.healthfile.OtherMetricsEnum;
import com.sportstech.model.library.healthfile.UnitOfMeasurement;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HealthFileMetricsServiceImpl implements HealthFileMetricsService {

	@Autowired
	private MetricsUtil metricsUtil;

	@Autowired
	private UserActivityMetricsRepository userActivityMetricsRepository;

	@Autowired
	private HealthMetricsEnumRepository healthMetricsEnumRepository;

	@Autowired
	private UserHealthMetricsRepository userHealthMetricsRepository;

	@Autowired
	private UserOtherMetricsRepository userOtherMetricsRepository;

	@Autowired
	private OtherMetricsRepository otherMetricsRepository;

	@Autowired
	private DailySummarisedHealthFileDataRepository dailySummarisedHealthFileDataRepository;

	@Autowired
	private ActivityMetricsEnumRepository activityMetricsEnumRepository;

	@Autowired
	private UserHealthFileDeviceRepository userHealthFileDeviceRepository;

	@Autowired
	private UserHealthFileSyncRepository userHealthFileSyncRepository;

	@Autowired
	private AppleHealthAppRepository appleHealthAppRepository;

	@Autowired
	private HealthConnectRepository healthConnectRepository;

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Autowired
	@Qualifier("fixedThreadPool")
	protected ExecutorService executor;

	@Override
	public void prepareUserMetricsAndGoals() {
		UserPrincipal userPrincipal = AuthUtil.getUserPrincipal();
		Long userId = userPrincipal.getUserId();

		LocalTimeResponseDTO localTimeResponse = metricsUtil.getLocalTime(Instant.now().getEpochSecond(),
				userPrincipal.getTimeZone());

		CountDownLatch countDownLatch = new CountDownLatch(4);

		executor.submit(() -> prepareActivityMetrics(userId, countDownLatch));
		executor.submit(() -> prepareHealthMetrics(userId, countDownLatch));
		executor.submit(() -> prepareOtherMetrics(userId, countDownLatch));
		executor.submit(() -> metricsUtil.prepareUserGoals(userId, localTimeResponse, countDownLatch));

		try {
			countDownLatch.await();
			log.info("Metrics and Goals prepared: {}", userId);
		} catch (InterruptedException e) {
			log.error("CountDown Interrupted", e);
		}
	}

	@Override
	public UserGoalRefreshDTO getUserGoalMetrics() {

		Long userId = AuthUtil.getUserPrincipal().getUserId();
		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		LocalTimeResponseDTO timeRes = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDateTime startOfday = timeRes.getLocalDateTime().toLocalDate().atStartOfDay();
		log.info("UserGoalMetrics :: Today's LocalDate : {}", startOfday);
		DailySummarisedHealthFileData summarisedData = dailySummarisedHealthFileDataRepository
				.findByDateTime(userId, startOfday).orElse(new DailySummarisedHealthFileData());

		List<UserGoal> userGoals = metricsUtil.getUserGoals(userId);

		List<UserGoalDataDTO> userGoalsDTO = new ArrayList<UserGoalDataDTO>();
		userGoals.forEach(userGoal -> {
			Object value = getMetricsValue(userGoal.getGoal().getValue(), summarisedData);
			UserGoalDataDTO goalData = UserGoalDataDTO.builder().displayName(userGoal.getGoal().getDisplayName()).value(value)
					.targetValue(userGoal.getTargetValue()).metricValue(userGoal.getGoal().getValue())
					.displayUnit(userGoal.getGoal().getUom().getDisplayName()).build();
			userGoalsDTO.add(goalData);
		});
		UserGoalDataDTO goalData = UserGoalDataDTO.builder().displayName("bpm")
				.value(Math.round(summarisedData.getHeartRate())).targetValue(0).displayUnit("bpm").metricValue("HEART_RATE")
				.build();
		userGoalsDTO.add(goalData);
		UserGoalRefreshDTO response = UserGoalRefreshDTO.builder().userGoals(userGoalsDTO).build();

		UserHealthFileSync syncData = userHealthFileSyncRepository.findByUserId(userId).orElse(new UserHealthFileSync());
		Optional<AppleHealthApp> healthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE");
		Optional<HealthConnect> healthConnect = healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE");
		response.setHealthAppConnected(healthApp.isPresent());
		response.setHealthConnect(healthConnect.isPresent());
		response.setLastSyncedTime(syncData.getLastSyncedTime());
		response.setHealthApp("Apple HealthApp");
		response.setSyncStatus(syncData.getStatus());

		return response;
	}

	@Override
	public List<UserActivityMetrics> getUserActivityMetrics(Long from, Long to) {

		Long userId = AuthUtil.getUserPrincipal().getUserId();
		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		LocalTimeResponseDTO localFromTime = metricsUtil.getLocalTime(from, timeZone);
		LocalTimeResponseDTO localToTime = metricsUtil.getLocalTime(to, timeZone);
		log.info("UserActivityMetrics :: localFromTime :{}, localToTime:{}", localFromTime, localToTime);

		SummarisedMetricsDTO summarisedData = dailySummarisedHealthFileDataRepository.findSummarisedBetweenDate(userId,
				localFromTime.getLocalDateTime(), localToTime.getLocalDateTime());

		List<UserGoal> userGoals = metricsUtil.getUserGoals(userId);

		List<UserActivityMetrics> activityMetrics = userActivityMetricsRepository.findByUser(userId);

		DailySummarisedHealthFileData totalSummarisedData = DailySummarisedHealthFileData.builder()
				.duration(summarisedData.getDuration()).calories(summarisedData.getCalories())
				.distance(summarisedData.getDistance()).steps(summarisedData.getSteps()).build();
		activityMetrics.forEach(acitivty -> {
			Object value = getMetricsValue(acitivty.getActivityMetrics().getValue(), totalSummarisedData);
			Object goalValue = getGoalValue(acitivty.getActivityMetrics().getValue(), userGoals);
			acitivty.setValue(value);
			acitivty.setGoalValue(goalValue);
			acitivty.setMetricValue(acitivty.getActivityMetrics().getValue());
			acitivty.setDisplayName(acitivty.getActivityMetrics().getDisplayName());
			acitivty.setDisplayUnit(acitivty.getActivityMetrics().getUomName());
			acitivty.setDisplayIcons(acitivty.getActivityMetrics().getIcons());
		});
		return activityMetrics;
	}

	@Override
	public UserHealthMetricsDTO getUserHealthMetrics(Long from, Long to) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		LocalTimeResponseDTO localFromTime = metricsUtil.getLocalTime(from, timeZone);
		LocalTimeResponseDTO localToTime = metricsUtil.getLocalTime(to, timeZone);
		log.info("UserHealthMetrics ::  localFromTime :{}, localToTime:{}", localFromTime, localToTime);

		SummarisedMetricsDTO summarisedData = dailySummarisedHealthFileDataRepository.findSummarisedBetweenDate(userId,
				localFromTime.getLocalDateTime(), localToTime.getLocalDateTime());

		List<UserHealthMetrics> healthMetrics = userHealthMetricsRepository.findByUser(userId);

		DailySummarisedHealthFileData totalSummarisedData = DailySummarisedHealthFileData.builder()
				.duration(summarisedData.getDuration()).calories(summarisedData.getCalories())
				.distance(summarisedData.getDistance()).steps(summarisedData.getSteps())
				.heartRate(summarisedData.getHeartRate()).heartRateVariability(summarisedData.getHeartRateVariability())
				.restingHeartRate(summarisedData.getRestingHeartRate()).sleep(summarisedData.getSleep()).build();
		healthMetrics.forEach(health -> {
			health.setMetricValue(health.getHealthMetrics().getValue());
			health.setDisplayName(health.getHealthMetrics().getDisplayName());
			health.setDisplayIcons(health.getHealthMetrics().getIcons());
			health.setDisplayUnit(health.getHealthMetrics().getUomName());
			health.setValue(getMetricsValue(health.getHealthMetrics().getValue(), totalSummarisedData));
		});

		// TODO for sleep & RHR

		Optional<UserHealthFileDevice> deviceOpt = userHealthFileDeviceRepository.findByUserId(userId);
		boolean deviceConnected = deviceOpt.map(UserHealthFileDevice::isDeviceConnected).orElse(false);
		String deviceName = deviceConnected ? deviceOpt.map(UserHealthFileDevice::getDeviceName).orElse(null) : null;
		UserHealthMetricsDTO responseDTO = UserHealthMetricsDTO.builder().userHealthMetrics(healthMetrics)
				.wearablesConnected(deviceConnected).deviceName(deviceName).build();
		return responseDTO;
	}

	@Override
	public List<UserOtherMetrics> getUserOtherMetrics(Long from, Long to) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();

		List<UserOtherMetrics> otherMetrics = userOtherMetricsRepository.findByUser(userId);

		otherMetrics.forEach(om -> {
			om.setMetricValue(om.getOtherMetrics().getValue());
			om.setDisplayName(om.getOtherMetrics().getDisplayName());
			om.setDisplayIcons(om.getOtherMetrics().getIcons());
			UnitOfMeasurement uom = om.getOtherMetrics().getUom();
			om.setDisplayUnit(Objects.nonNull(uom) ? uom.getDisplayName() : "");
			Object value = 0;
			if ("BMI".equals(om.getOtherMetrics().getValue())) {
				Optional<Long> bmi = dailySummarisedHealthFileDataRepository.getLatestBMI(userId);
				value = bmi.isPresent() ? bmi.get() : 0;
			} else if ("WEIGHT".equals(om.getOtherMetrics().getValue())) {
				Optional<DailySummarisedHealthFileData> dailyData = dailySummarisedHealthFileDataRepository
						.getLatestDailyData(userId);
				value = dailyData.isPresent() ? dailyData.get().getWeight() : 0;
			}
			om.setValue(value);
		});

		return otherMetrics;
	}

	private Object getGoalValue(String activity, List<UserGoal> userGoals) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();

		return userGoals.stream().filter(userGoal -> activity.equals(userGoal.getGoal().getValue())).map(
				userGoal -> metricsUtil.getTotalGoalTarget(userId, userGoal.getGoal().getId(), userGoal.getLocalDateTime(), 7L))
				.findFirst().orElse(0);

	}

	private UserActivityMetrics createUserActivityMetrics(Long userId, ActivityMetricsEnum metric) {
		UserActivityMetrics userActivityMetrics = new UserActivityMetrics();
		userActivityMetrics.setUser(User.builder().id(userId).build());
		userActivityMetrics.setActivityMetrics(metric);
		return userActivityMetrics;
	}

	private UserHealthMetrics createUserHealthMetrics(Long userId, HealthMetricsEnum metric) {
		UserHealthMetrics userHealthMetrics = new UserHealthMetrics();
		userHealthMetrics.setUser(User.builder().id(userId).build());
		userHealthMetrics.setHealthMetrics(metric);
		return userHealthMetrics;
	}

	private UserOtherMetrics createUserOtherMetrics(Long userId, OtherMetricsEnum metric) {
		UserOtherMetrics userOtherMetrics = new UserOtherMetrics();
		userOtherMetrics.setUser(User.builder().id(userId).build());
		userOtherMetrics.setOtherMetrics(metric);
		return userOtherMetrics;
	}

	private Object getMetricsValue(String activity, DailySummarisedHealthFileData data) {

		switch (activity) {
			case "DURATION":
				return data.getDuration();
			case "CALORIES":
				return (data.getCalories() != null) ? Math.round(data.getCalories()) : 0;
			case "STEPS":
				return data.getSteps();
			case "DISTANCE":
				return data.getDistance();
			case "HEART_RATE":
				return (data.getHeartRate() != null) ? Math.round(data.getHeartRate()) : 0;
			case "HEART_RATE_VARIABILITY":
				return (data.getHeartRateVariability() != null) ? Math.round(data.getHeartRateVariability()) : 0;
			case "RESTING_HEART_RATE":
				return (data.getRestingHeartRate() != null) ? Math.round(data.getRestingHeartRate()) : 0;
			case "SLEEP":
				return data.getSleep();
			case "BMI":
				return data.getBMI();
			case "WEIGHT":
				return data.getWeight();
			default:
				log.error("no match found for getMetricsValue");
				return 0;
		}
	}

	private void prepareActivityMetrics(Long userId, CountDownLatch countDownLatch) {
		try {
			List<UserActivityMetrics> activityMetrics = userActivityMetricsRepository.findByUser(userId);
			Sort sort = Sort.by(Sort.Order.asc("index"));
			List<ActivityMetricsEnum> metrics = activityMetricsEnumRepository.findAll(sort);

			if (activityMetrics.size() < metrics.size()) {

				List<Long> existingMetricIds = activityMetrics.stream()
						.map(userMetric -> userMetric.getActivityMetrics().getId()).toList();

				List<UserActivityMetrics> newMetrics = metrics.stream()
						.filter(metric -> !existingMetricIds.contains(metric.getId()))
						.map(metric -> createUserActivityMetrics(userId, metric)).collect(Collectors.toList());

				userActivityMetricsRepository.saveAll(newMetrics);

			}
		} catch (Exception e) {
			log.error("Exception occured while creating Activity Metrics for user " + userId, e);
		} finally {
			log.info("Activity Metrics prepared: {}", userId);
			countDownLatch.countDown();
		}

	}

	private void prepareHealthMetrics(Long userId, CountDownLatch countDownLatch) {
		try {
			List<UserHealthMetrics> healthMetrics = userHealthMetricsRepository.findByUser(userId);
			Sort sort = Sort.by(Sort.Order.asc("index"));
			List<HealthMetricsEnum> metrics = healthMetricsEnumRepository.findAll(sort);
			if (healthMetrics.size() < metrics.size()) {

				List<Long> existingMetricIds = healthMetrics.stream().map(userMetric -> userMetric.getHealthMetrics().getId())
						.toList();

				List<UserHealthMetrics> newMetrics = metrics.stream()
						.filter(metric -> !existingMetricIds.contains(metric.getId()))
						.map(metric -> createUserHealthMetrics(userId, metric)).collect(Collectors.toList());

				userHealthMetricsRepository.saveAll(newMetrics);

			}
		} catch (Exception e) {
			log.error("Exception occured while creating Health Metrics for user " + userId, e);
		} finally {
			log.info("Health Metrics prepared: {}", userId);
			countDownLatch.countDown();
		}

	}

	private void prepareOtherMetrics(Long userId, CountDownLatch countDownLatch) {
		try {
			List<UserOtherMetrics> otherMetrics = userOtherMetricsRepository.findByUser(userId);
			Sort sort = Sort.by(Sort.Order.asc("index"));
			List<OtherMetricsEnum> metrics = otherMetricsRepository.findAll(sort);
			if (otherMetrics.size() < metrics.size()) {

				List<Long> existingMetricIds = otherMetrics.stream().map(userMetric -> userMetric.getOtherMetrics().getId())
						.toList();

				List<UserOtherMetrics> newMetrics = metrics.stream()
						.filter(metric -> !existingMetricIds.contains(metric.getId()))
						.map(metric -> createUserOtherMetrics(userId, metric)).collect(Collectors.toList());

				userOtherMetricsRepository.saveAll(newMetrics);

			}
		} catch (Exception e) {
			log.error("Exception occured while creating Other Metrics for user " + userId, e);
		} finally {
			log.info("Other Metrics prepared: {}", userId);
			countDownLatch.countDown();
		}

	}

}
