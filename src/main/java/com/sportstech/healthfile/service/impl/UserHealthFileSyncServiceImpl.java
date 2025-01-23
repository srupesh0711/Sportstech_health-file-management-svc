package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import com.sportstech.healthfile.repository.UserHealthFileSyncRepository;
import com.sportstech.healthfile.service.UserHealthFileSyncService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.UserHealthFileSync;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.kafka.SyncDataUpdateEventData;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserHealthFileSyncServiceImpl implements UserHealthFileSyncService {

	@Autowired
	private UserHealthFileSyncRepository userHealthFileSyncRepository;

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Value("${kafka.topic.health.file.refresh.update}")
	private String syncDataUpdateTopic;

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
		syncData.setStatus("INITIATED");
		syncData.setUser(User.builder().id(userId).build());

		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		LocalTimeResponseDTO fromDate = metricsUtil.getLocalTime(syncData.getLastSyncedTime().getEpochSecond(), timeZone);
		LocalTimeResponseDTO toDate = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDate startDate = fromDate.getLocalDateTime().toLocalDate();
		LocalDate endDate = toDate.getLocalDateTime().toLocalDate();
		log.info("User intialised sync userId:{} from : {} , to: {}, timezone: {}, lastSyncTime:{}", userId, fromDate,
				toDate, timeZone, syncData.getLastSyncedTime().getEpochSecond());
		List<String> dates = new ArrayList<>();
		while (!startDate.isAfter(endDate)) {
			dates.add(startDate.toString()); // Add date as a string (e.g., "2024-12-01")
			startDate = startDate.plusDays(1); // Increment to the next day
		}
		List<String> sources = List.of("HEALTH_APP");
		log.info("User intialised sync userId:{}, datescalculated:{}", userId, dates);
		Set<String> pendingDates = initializeSync(userId, dates, sources);
		log.info("User intialised sync userId:{} ,pendingDates:{} ", userId, pendingDates);
		sendNotification(userId);
		syncData = userHealthFileSyncRepository.save(syncData);
		syncData.setPendingDates(pendingDates);
		return syncData;
	}

	private Set<String> initializeSync(Long userId, List<String> dates, List<String> sources) {
		Set<String> completedDates = new HashSet<>();
		RSet<String> pendingDatesSet = redissonClient.getSet("pending_dates:" + userId);
		log.info("User intialised sync userId:{}, pendingDatesSet:{}", userId, pendingDatesSet);
		for (String date : dates) {
			RSet<String> pendingSourcesSet = redissonClient.getSet("pending_sources:" + userId + ":" + date);
			pendingSourcesSet.addAll(sources); // Add all sources for each date
			pendingDatesSet.add(date); // Track the date

			RSet<String> completedSourcesSet = redissonClient.getSet("completed_sources:" + userId + ":" + date);
			if (completedSourcesSet.containsAll(sources)) {
				completedDates.add(date);
			}

		}
		Set<String> realPendingDates = new HashSet<>(pendingDatesSet);
		log.info("User intialised sync userId:{}, completedDates:{}", userId, completedDates);
		realPendingDates.removeAll(completedDates);
		log.info("User intialised sync userId:{}, realPendingDates:{}", userId, realPendingDates);
		return realPendingDates;
	}

	private void sendNotification(Long userId) {
		SyncDataUpdateEventData syncData = SyncDataUpdateEventData.builder().syncStatus("INPROGRESS").userId(userId)
				.build();
		Event<SyncDataUpdateEventData> updateEvent = Event.<SyncDataUpdateEventData>builder()
				.name("health-file-refresh-update").token(AuthUtil.getAuthToken()).data(syncData).build();
		kafkaUtil.sendMessage(syncDataUpdateTopic, userId.toString(), updateEvent);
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

}
