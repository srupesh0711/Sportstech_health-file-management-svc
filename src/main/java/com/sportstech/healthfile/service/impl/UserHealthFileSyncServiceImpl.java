package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.redisson.api.RMap;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sportstech.config.model.Event;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.config.util.KafkaUtil;
import com.sportstech.healthfile.repository.AppleHealthAppRepository;
import com.sportstech.healthfile.repository.HealthConnectRepository;
import com.sportstech.healthfile.repository.UserHealthFileDeviceRepository;
import com.sportstech.healthfile.repository.UserHealthFileSyncRepository;
import com.sportstech.healthfile.service.UserHealthFileSyncService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.AppleHealthApp;
import com.sportstech.model.healthfile.HealthConnect;
import com.sportstech.model.healthfile.UserHealthFileDevice;
import com.sportstech.model.healthfile.UserHealthFileSync;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.kafka.FitbitDataSyncEventData;
import com.sportstech.model.healthfile.kafka.SyncDataUpdateEventData;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserHealthFileSyncServiceImpl implements UserHealthFileSyncService {

	@Autowired
	private UserHealthFileSyncRepository userHealthFileSyncRepository;

	@Autowired
	private AppleHealthAppRepository appleHealthAppRepository;

	@Autowired
	private UserHealthFileDeviceRepository userHealthFileDeviceRepository;

	@Autowired
	private HealthConnectRepository healthConnectRepository;

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Value("${kafka.topic.health.file.refresh.update}")
	private String syncDataUpdateTopic;

	@Value("${kafka.topic.fitbit.data.sync.initiate}")
	private String fitbitSyncInitiate;

	@Autowired
	private RedissonClient redissonClient;

	@Autowired
	private MetricsUtil metricsUtil;

	@Autowired
	private KafkaUtil kafkaUtil;

	@Override
	public UserHealthFileSync inititateSync() {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		UserHealthFileSync syncData = userHealthFileSyncRepository.findByUserId(userId).orElse(new UserHealthFileSync());
		UserHealthFileDevice healthFileDevice = userHealthFileDeviceRepository.findByUserId(userId)
				.orElse(new UserHealthFileDevice());
		Optional<AppleHealthApp> healthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE");
		Optional<HealthConnect> healthConnect = healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE");
		RSet<String> pendingSources = redissonClient.getSet("healthfile_sync_pending_sources:" + userId);

		List<String> sources = new ArrayList<>();
		if (healthApp.isPresent()) {
			sources.add("HEALTH_APP");
			pendingSources.add("HEALTH_APP");
		}
		if (healthConnect.isPresent()) {
			sources.add("HEALTH_CONNECT");
			pendingSources.add("HEALTH_CONNECT");
		}
		if (healthFileDevice.isDeviceConnected() && "FITBIT".equalsIgnoreCase(healthFileDevice.getDeviceName())) {
			sources.add("FITBIT");
			pendingSources.add("FITBIT");
		}

		log.info("sources at starting :{}", sources);
		if (sources.isEmpty()) {
			syncData.setStatus("COMPLETED");
			syncData.setLastSyncedTime(Instant.now());
			log.info("sources at starting completed");
		} else {
			Set<String> pendingDates = initializeSync(userId, sources, healthApp, healthConnect);
			RSet<String> currentPendingSources = redissonClient.getSet("healthfile_sync_pending_sources:" + userId);
			log.info("currentPendingSources userId:{}, pendingSources:{}", userId, currentPendingSources);
			log.info("currentPendingSources userId:{}, pendingDates:{}", userId, pendingDates);
			if (!currentPendingSources.isEmpty()) {
				syncData.setStatus("INITIATED");
				sendNotification(userId);
				syncData.setPendingDates(pendingDates);
				if (currentPendingSources.contains("FITBIT")) {
					initiatedFitbitSync(userId);
				}
				log.info("if");
			} else {
				syncData.setStatus("COMPLETED");
				syncData.setLastSyncedTime(Instant.now());
			}
		}
		syncData.setUser(User.builder().id(userId).build());
		syncData = userHealthFileSyncRepository.save(syncData);
		return syncData;
	}

	private Set<String> initializeSync(Long userId, List<String> sources, Optional<AppleHealthApp> healthApp,
			Optional<HealthConnect> healthConnect) {
		Set<String> realPendingDates = new HashSet<>();
		RSet<String> pendingSources = redissonClient.getSet("healthfile_sync_pending_sources:" + userId);

		// TODO remove this in next release.. added to remove incorrect source
		boolean removed = pendingSources.remove("HEALTH_APAP");
		if (removed) {
			log.info("Removed HEALTH_APAP for userId:{} ", userId);
		}

		if ("STLIOS".equalsIgnoreCase(AuthUtil.getUserPrincipal().getUserActivityData().getClient())
				&& sources.contains("HEALTH_APP")) {
			Set<String> completedDates = new HashSet<>();
			RSet<String> pendingDatesSet = redissonClient.getSet("pending_dates:" + userId);
			List<String> pendingDates = appleHealthAppSyncPendingDates(healthApp.get());
			for (String date : pendingDates) {
				RSet<String> pendingSourcesSet = redissonClient.getSet("pending_sources:" + userId + ":" + date);
				pendingSourcesSet.add("HEALTH_APP"); // Add all sources for each date
				pendingDatesSet.add(date); // Track the date

				RSet<String> completedSourcesSet = redissonClient.getSet("completed_sources:" + userId + ":" + date);
				if (completedSourcesSet.containsAll(sources)) {
					completedDates.add(date);
				}
			}
			realPendingDates = new HashSet<>(pendingDatesSet);
			realPendingDates.removeAll(completedDates);

			sources.remove("HEALTH_CONNECT");
			pendingSources.remove("HEALTH_CONNECT");

			log.info("pendingSources inside User intialised sync userId:{}, realPendingDates:{}", userId, realPendingDates);
			log.info("pendingSources inside userId:{}, pendingSources:{}", userId, pendingSources);
		} else if ("STLANDROID".equalsIgnoreCase(AuthUtil.getUserPrincipal().getUserActivityData().getClient())
				&& sources.contains("HEALTH_CONNECT")) {
			Set<String> completedDates = new HashSet<>();
			RSet<String> pendingDatesSet = redissonClient.getSet("health_connect_pending_dates:" + userId);
			List<String> pendingDates = healthConnectSyncPendingDates(healthConnect.get());
			for (String date : pendingDates) {
				RSet<String> pendingSourcesSet = redissonClient.getSet("pending_sources:" + userId + ":" + date);
				pendingSourcesSet.add("HEALTH_CONNECT"); // Add all sources for each date
				pendingDatesSet.add(date); // Track the date

				RSet<String> completedSourcesSet = redissonClient.getSet("completed_sources:" + userId + ":" + date);
				if (completedSourcesSet.containsAll(sources)) {
					completedDates.add(date);
				}
			}
			realPendingDates = new HashSet<>(pendingDatesSet);
			realPendingDates.removeAll(completedDates);

			sources.remove("HEALTH_APP");
			pendingSources.remove("HEALTH_APP");

			log.info("pendingSources inside User intialised sync userId:{}, realPendingDates:{}", userId, realPendingDates);
			log.info("pendingSources inside userId:{}, pendingSources:{}", userId, pendingSources);
		} else {
			sources.remove("HEALTH_APP");
			pendingSources.remove("HEALTH_APP");
			log.info("pendingSources inside userId:{}, else  pendingSources:{}", userId, pendingSources);
		}
		return realPendingDates;
	}

	private void sendNotification(Long userId) {
		SyncDataUpdateEventData syncData = SyncDataUpdateEventData.builder().syncStatus("INPROGRESS").userId(userId)
				.build();
		Event<SyncDataUpdateEventData> updateEvent = Event.<SyncDataUpdateEventData>builder()
				.name("health-file-refresh-update").token(AuthUtil.getAuthToken()).data(syncData).build();
		kafkaUtil.sendMessage(syncDataUpdateTopic, userId.toString(), updateEvent);
	}

	private void initiatedFitbitSync(Long userId) {
		log.info("fitbit sync initiated at {}", Instant.now());
		FitbitDataSyncEventData syncData = FitbitDataSyncEventData.builder().build();
		Event<FitbitDataSyncEventData> updateEvent = Event.<FitbitDataSyncEventData>builder()
				.name("health-file-refresh-initiate-sync").token(AuthUtil.getAuthToken()).data(syncData).time(Instant.now())
				.build();
		kafkaUtil.sendMessage(fitbitSyncInitiate, userId.toString(), updateEvent);
	}

	@Override
	public void readTempStorage(Long userId, List<String> dates, List<String> sources) {
		RSet<String> pendingDatesSet = redissonClient.getSet("pending_dates:" + userId);
		log.info("pendingDatesSet : {}", pendingDatesSet);
		for (String date : dates) {
			RSet<String> pendingSourcesSet = redissonClient.getSet("pending_sources:" + userId + ":" + date);
			RSet<String> completedSourcesSet = redissonClient.getSet("completed_sources:" + userId + ":" + date);
			log.info("pendingSourcesSet : {}", pendingSourcesSet);
			log.info("completedSourcesSet : {}", completedSourcesSet);
		}
	}

	@Override
	public void clearTempStorage(Long userId, List<String> dates, List<String> sources) {
		RSet<String> pendingDatesSet = redissonClient.getSet("pending_dates:" + userId);
		Map<String, Map<String, String>> aggregatedData = new HashMap<>();
		log.info("delete pendingDatesSet : {}", pendingDatesSet);
		for (String date : dates) {
			RMap<String, String> tempSyncMap = redissonClient.getMap("temp_sync:" + userId + ":" + date);
			aggregatedData.put(date, tempSyncMap.readAllMap());

			// Optionally clear completed sources and temp sync

			redissonClient.getSet("pending_sources:" + userId + ":" + date).delete();
			redissonClient.getSet("completed_sources:" + userId + ":" + date).delete();
			tempSyncMap.delete();
		}
		redissonClient.getSet("pending_dates:" + userId).delete();

		log.info("after deletion pendingDatesSet : {}", pendingDatesSet);
		for (String date : pendingDatesSet) {
			RSet<String> pendingSourcesSet = redissonClient.getSet("pending_sources:" + userId + ":" + date);
			RSet<String> completedSourcesSet = redissonClient.getSet("completed_sources:" + userId + ":" + date);
			log.info("after deletion pendingSourcesSet : {}", pendingSourcesSet);
			log.info("after deletion completedSourcesSet : {}", completedSourcesSet);
		}
	}

	private List<String> appleHealthAppSyncPendingDates(AppleHealthApp healthApp) {
		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		LocalTimeResponseDTO fromDate = metricsUtil.getLocalTime(healthApp.getLastSyncInTime().getEpochSecond(), timeZone);
		LocalTimeResponseDTO toDate = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDate startDate = fromDate.getLocalDateTime().toLocalDate();
		LocalDate endDate = toDate.getLocalDateTime().toLocalDate();
		List<String> pendingDates = new ArrayList<>();
		while (!startDate.isAfter(endDate)) {
			pendingDates.add(startDate.toString()); // Add date as a string (e.g., "2024-12-01")
			startDate = startDate.plusDays(1); // Increment to the next day
		}
		log.info("pendingDates appleHealthAppSyncPendingDates:{}", pendingDates);
		return pendingDates;
	}

	private List<String> healthConnectSyncPendingDates(HealthConnect healthConnect) {
		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		LocalTimeResponseDTO fromDate = metricsUtil.getLocalTime(healthConnect.getLastSyncInTime().getEpochSecond(),
				timeZone);
		LocalTimeResponseDTO toDate = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDate startDate = fromDate.getLocalDateTime().toLocalDate();
		LocalDate endDate = toDate.getLocalDateTime().toLocalDate();
		List<String> pendingDates = new ArrayList<>();
		while (!startDate.isAfter(endDate)) {
			pendingDates.add(startDate.toString()); // Add date as a string (e.g., "2024-12-01")
			startDate = startDate.plusDays(1); // Increment to the next day
		}
		log.info("pendingDates healthConnectSyncPendingDates:{}", pendingDates);
		return pendingDates;
	}

}
