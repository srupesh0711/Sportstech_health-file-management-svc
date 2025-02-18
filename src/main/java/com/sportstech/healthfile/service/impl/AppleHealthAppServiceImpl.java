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
import com.sportstech.healthfile.repository.AppleHealthAppRepository;
import com.sportstech.healthfile.repository.UserHealthFileSyncRepository;
import com.sportstech.healthfile.service.AppleHealthAppService;
import com.sportstech.model.healthfile.AppleHealthApp;
import com.sportstech.model.healthfile.UserHealthFileSync;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AppleHealthAppServiceImpl implements AppleHealthAppService {

	@Autowired
	private RedissonClient redissonClient;

	@Autowired
	private AppleHealthAppRepository appleHealthAppRepository;

	@Autowired
	private UserHealthFileSyncRepository userHealthFileSyncRepository;

	@Override
	public String connectDevice(HealthAppConnectionDTO req) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		User user = User.builder().id(userId).build();
		log.info("health app exists : {}", userId);
		RLock lock = redissonClient.getFairLock("HealthAppConnect-" + userId);
		try {
			lock.lock(3, TimeUnit.SECONDS);
			Optional<AppleHealthApp> healthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE");
			if (healthApp.isPresent()) {
				throw new SportstechException(HttpStatus.CONFLICT, "User already has active connection");
			} else {
				AppleHealthApp newAppleHealthApp = AppleHealthApp.builder().user(user).connectionTime(Instant.now())
						.lastSyncedTime(Instant.now()).status("ACTIVE").healthApp(true).build();
				appleHealthAppRepository.save(newAppleHealthApp);
				Optional<UserHealthFileSync> syncData = userHealthFileSyncRepository.findByUserId(userId);
				UserHealthFileSync sync = null;
				if (syncData.isPresent()) {
					sync = syncData.get();
					if (sync.isResetLastSyncedTime()) {
						sync.setLastSyncedTime(newAppleHealthApp.getConnectionTime());
					}
				} else {
					sync = UserHealthFileSync.builder().user(user).lastSyncedTime(newAppleHealthApp.getConnectionTime())
							.resetLastSyncedTime(false).status("COMPLETED").build();
				}
				userHealthFileSyncRepository.save(sync);
			}
		} catch (Exception e) {
			log.error(String.format("Error HealthApp Connect for user %s", userId), e.getMessage());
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
		AppleHealthApp appleHealthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health app connection");
		});
		appleHealthApp.setHealthApp(false);
		appleHealthApp.setDisconnectionTime(Instant.now());
		appleHealthApp.setStatus("INACTIVE");
		appleHealthAppRepository.save(appleHealthApp);
		return "Disconnected";
	}

	@Override
	public String deactivateDevice(HealthAppConnectionDTO req) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		log.info("health app deactivate : {}", userId);
		AppleHealthApp appleHealthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health app connection");
		});
		appleHealthApp.setHealthApp(false);
		appleHealthApp.setDisconnectionTime(Instant.now());
		appleHealthApp.setStatus("INACTIVE");
		appleHealthAppRepository.save(appleHealthApp);

		UserHealthFileSync sync = null;
		Optional<UserHealthFileSync> syncData = userHealthFileSyncRepository.findByUserId(userId);
		if (syncData.isPresent()) {
			sync = syncData.get();
			sync.setResetLastSyncedTime(true);
			userHealthFileSyncRepository.save(sync);
		}

		return "Deactivated";
	}

	@Override
	public AppleHealthApp findHealthApp() {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		log.info("health app find : {}", userId);
		return appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health app connection");
		});
	}

	@Override
	public AppleHealthApp updateData(Map<String, Object> requestBody) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		AppleHealthApp appleHealthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health app connection");
		});
		RestUtil.applyPatch(appleHealthApp, requestBody, AppleHealthApp.class);
		return appleHealthAppRepository.save(appleHealthApp);
	}

}
