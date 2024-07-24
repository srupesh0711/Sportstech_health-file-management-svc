package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sportstech.healthfile.controller.dto.HealthFileMetricsDTO;
import com.sportstech.healthfile.controller.dto.UserConnectedDeviceDTO;
import com.sportstech.healthfile.repository.ClientEnumRepository;
import com.sportstech.healthfile.repository.UserHealthFileDeviceRepository;
import com.sportstech.healthfile.repository.UserHealthFileViewRepository;
import com.sportstech.healthfile.service.HealthFileMetricsService;
import com.sportstech.model.healthfile.enums.DeviceTypes;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HealthFileMetricsServiceImpl implements HealthFileMetricsService {

	@Autowired
	private UserHealthFileViewRepository userHealthFileViewRepository;

	@Autowired
	private UserHealthFileDeviceRepository userHealthFileDeviceRepository;

	@Autowired
	private ClientEnumRepository clientEnumRepository;

	@Override
	public List<HealthFileMetricsDTO> findDeviceMetrics(String platform, String deviceType, Long fromDate, Long toDate) {
		List<String> platformslist = new ArrayList<String>();
		List<String> deviceTypeList = new ArrayList<String>();

		// platform types List
		if ("ALL".equals(platform)) {
			platformslist.addAll(clientEnumRepository.getAllClientNames());
		} else {
			platformslist.add(platform);
		}

		// device types list
		if ("ALL".equals(deviceType)) {
			deviceTypeList.addAll(Arrays.stream(DeviceTypes.values()).map(Enum::name).collect(Collectors.toList()));
		} else {
			deviceTypeList.add(deviceType);
		}

		// Use default dates if fromDate or toDate are null
		fromDate = (fromDate == null) ? (long) 0000000000 : fromDate;
		toDate = (toDate == null) ? Instant.now().getEpochSecond() : toDate;

		List<HealthFileMetricsDTO> totalConnectedDevices = userHealthFileViewRepository
				.countOfConnectedDevices(platformslist, deviceTypeList, fromDate, toDate);

		return totalConnectedDevices;

	}

	@Override
	public UserConnectedDeviceDTO getUserConnectedDevice() {
		UserConnectedDeviceDTO deviceConnected = UserConnectedDeviceDTO.builder()
				.activeConnectedDevice(userHealthFileDeviceRepository.findActiveDevice()).build();
		return deviceConnected;
	}

}
