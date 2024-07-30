package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;
import com.sportstech.healthfile.repository.UserHealthFileViewRepository;
import com.sportstech.healthfile.service.HealthFileDashboardService;

@Service
public class HealthFileDashbaordServiceImpl implements HealthFileDashboardService {

	@Autowired
	private UserHealthFileViewRepository userHealthFileViewRepository;

	@Override
	public List<HealthFileMetricsDTO> findDeviceMetrics(Long fromDate, Long toDate) {
		fromDate = (fromDate == null) ? (long) 0000000000 : fromDate;
		toDate = (toDate == null) ? Instant.now().getEpochSecond() : toDate;
		return userHealthFileViewRepository.findCountByDeviceType(fromDate, toDate);
	}

}
