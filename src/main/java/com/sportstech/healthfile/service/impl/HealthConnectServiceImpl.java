package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sportstech.config.exception.SportstechException;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.config.util.RestUtil;
import com.sportstech.healthfile.controller.dto.HealthAppConnectionDTO;
import com.sportstech.healthfile.repository.HealthConnectRepository;
import com.sportstech.healthfile.repository.UserHealthFileSyncRepository;
import com.sportstech.healthfile.service.HealthConnectService;
import com.sportstech.model.healthfile.HealthConnect;
import com.sportstech.model.healthfile.UserHealthFileSync;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HealthConnectServiceImpl implements HealthConnectService {

	@Autowired
	private RedissonClient redissonClient;

	@Autowired
	private HealthConnectRepository healthConnectRepository;

	@Autowired
	private UserHealthFileSyncRepository userHealthFileSyncRepository;

	@Override
	public String connectDevice(HealthAppConnectionDTO req) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		User user = User.builder().id(userId).build();
		log.info("health connect exists : {}", userId);
		RLock lock = redissonClient.getFairLock("HealthConnect-" + userId);
		try {
			lock.lock(3, TimeUnit.SECONDS);
			Optional<HealthConnect> healthConnect = healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE");
			if (healthConnect.isPresent()) {
				throw new SportstechException(HttpStatus.CONFLICT, "User already has active connection");
			} else {
				HealthConnect newHealthConnect = HealthConnect.builder().user(user).connectionTime(Instant.now())
						.lastSyncInTime(Instant.now()).status("ACTIVE").healthConnect(req.isHealthConnect()).build();
				healthConnectRepository.save(newHealthConnect);
				Optional<UserHealthFileSync> syncData = userHealthFileSyncRepository.findByUserId(userId);
				UserHealthFileSync sync = null;
				if (syncData.isPresent()) {
					sync = syncData.get();
					if (sync.isResetLastSyncedTime()) {
						sync.setLastSyncedTime(newHealthConnect.getConnectionTime());
					}
				} else {
					sync = UserHealthFileSync.builder().user(user).lastSyncedTime(newHealthConnect.getConnectionTime())
							.resetLastSyncedTime(false).status("COMPLETED").build();
				}
				userHealthFileSyncRepository.save(sync);
			}
		} catch (Exception e) {
			log.error(String.format("Error HealthConnect - Connect for user %s", userId), e.getMessage());
		} finally {
			if (Objects.nonNull(lock) && lock.isLocked() && lock.isHeldByCurrentThread()) {
				lock.unlock();
				log.info("Released lock for user: {}", userId);
			}
		}
		return "Connected";
	}

	@Override
	public String disconnectDevice(HealthAppConnectionDTO req) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		log.info("health app disconnect : {}", userId);
		HealthConnect healthConnect = healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health connect connection");
		});
		healthConnect.setHealthConnect(req.isHealthConnect());
		healthConnect.setDisconnectionTime(Instant.now());
		healthConnect.setStatus("INACTIVE");
		healthConnectRepository.save(healthConnect);
		return "Disconnected";
	}

	@Override
	public HealthConnect findHealtConnect() {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		log.info("health connect find : {}", userId);
		return healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health connect connection");
		});
	}

	@Override
	public HealthConnect updateData(Map<String, Object> requestBody) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		HealthConnect healthConnect = healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health app connection");
		});
		RestUtil.applyPatch(healthConnect, requestBody, HealthConnect.class);
		return healthConnectRepository.save(healthConnect);
	}

}
