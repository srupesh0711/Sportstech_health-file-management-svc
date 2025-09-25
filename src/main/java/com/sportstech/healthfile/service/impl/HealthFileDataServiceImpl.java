package com.sportstech.healthfile.service.impl;

import java.time.Instant;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import com.sportstech.config.request.filter.SptRsqlArgs;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.repository.AppleHealthAppRepository;
import com.sportstech.healthfile.repository.HealthConnectRepository;
import com.sportstech.healthfile.repository.HealthFileDataRepository;
import com.sportstech.healthfile.service.HealthFileDataService;
import com.sportstech.model.healthfile.AppleHealthApp;
import com.sportstech.model.healthfile.HealthConnect;
import com.sportstech.model.healthfile.HealthFileData;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class HealthFileDataServiceImpl implements HealthFileDataService {

	@Autowired
	private HealthFileDataRepository healthFileDataRepository;

	@Autowired
	private AppleHealthAppRepository appleHealthAppRepository;

	@Autowired
	private HealthConnectRepository healthConnectRepository;

	@Override
	public Page<HealthFileData> find(SptRsqlArgs args) {
		Page<HealthFileData> healthFileData = null;
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		User user = User.builder().id(userId).build();

		AppleHealthApp healthApp = appleHealthAppRepository.findByUserIdAndStatus(userId, "ACTIVE").orElseThrow(() -> {
			throw new ResourceNotFoundException("Could not find user health app connection");
		});
		Instant from = healthApp.getLastSyncedTime();
		Instant to = Instant.now();

		Specification<HealthFileData> clientMatches = (root, query, builder) -> builder.notEqual(root.get("client"),
				"STLIOS");
		Specification<HealthFileData> source = (root, query, builder) -> builder.equal(root.get("sourceType"), "INTERNAL");
		Specification<HealthFileData> userMatches = (root, query, builder) -> builder.equal(root.get("user"), user);
		Specification<HealthFileData> startFrom = (root, query, builder) -> builder.greaterThan(root.get("startTime"),
				from);
		Specification<HealthFileData> toDate = (root, query, builder) -> builder.lessThanOrEqualTo(root.get("startTime"),
				to);

		if (StringUtils.isNotBlank(args.getSearch())) {
			healthFileData = healthFileDataRepository.findAll(clientMatches.and(source).and(userMatches).and(startFrom)
					.and(toDate).and((Specification<HealthFileData>) args.getSpec()), args.getPageable());
		} else {
			healthFileData = healthFileDataRepository
					.findAll(clientMatches.and(source).and(userMatches).and(startFrom).and(toDate), args.getPageable());
		}
		return healthFileData;

	}

	@Override
	public Page<HealthFileData> findHealthFileDataFromHealthConnect(SptRsqlArgs args) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		User user = User.builder().id(userId).build();

		HealthConnect hc = healthConnectRepository.findByUserIdAndStatus(userId, "ACTIVE")
				.orElseThrow(() -> new ResourceNotFoundException("Could not find user HealthConnect connection"));

		Instant from = hc.getLastSyncOutTime();
		Instant to = Instant.now();

		Specification<HealthFileData> notStlIos = (root, q, cb) -> cb.notEqual(root.get("client"), "STLANDROID");
		Specification<HealthFileData> internalSource = (root, q, cb) -> cb.equal(root.get("sourceType"), "INTERNAL");
		Specification<HealthFileData> sameUser = (root, q, cb) -> cb.equal(root.get("user"), user);
		Specification<HealthFileData> startFrom = (root, q, cb) -> cb.greaterThan(root.get("startTime"), from);
		Specification<HealthFileData> toDate = (root, q, cb) -> cb.lessThanOrEqualTo(root.get("startTime"), to);

		Specification<HealthFileData> baseSpec = notStlIos.and(internalSource).and(sameUser).and(startFrom).and(toDate);

		if (StringUtils.isNotBlank(args.getSearch())) {
			return healthFileDataRepository.findAll(baseSpec.and((Specification<HealthFileData>) args.getSpec()),
					args.getPageable());
		} else {
			return healthFileDataRepository.findAll(baseSpec, args.getPageable());
		}
	}

}
