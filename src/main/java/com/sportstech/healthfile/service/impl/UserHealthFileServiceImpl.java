package com.sportstech.healthfile.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sportstech.healthfile.controller.dto.ConnectedDeviceDetails;
import com.sportstech.healthfile.controller.dto.UserHealthFileConnectedDeviceDTO;
import com.sportstech.healthfile.repository.AppleWatchRepository;
import com.sportstech.healthfile.repository.FitbitDeviceRepository;
import com.sportstech.healthfile.repository.GarminRepository;
import com.sportstech.healthfile.service.UserHealthFileService;
import com.sportstech.model.healthfile.AppleWatch;
import com.sportstech.model.healthfile.enums.DeviceTypes;
import com.sportstech.model.healthfile.fitbit.FitbitDevice;
import com.sportstech.model.healthfile.garmin.Garmin;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserHealthFileServiceImpl implements UserHealthFileService {

	@Autowired
	private FitbitDeviceRepository fitbitDeviceRepository;

	@Autowired
	private AppleWatchRepository appleWatchRepository;

	@Autowired
	private GarminRepository garminRepository;

	@Override
	public UserHealthFileConnectedDeviceDTO getUserHealthFileConnectedDevice(Long userId) {
		List<ConnectedDeviceDetails> connectedDeviceDetailsList = new ArrayList<>();

		ConnectedDeviceDetails connectedDeviceDetails = new ConnectedDeviceDetails();
		Optional<FitbitDevice> fitbitDeviceData = fitbitDeviceRepository.findByUserIdAndOrderBy(userId);
		connectedDeviceDetails.setDeviceName(DeviceTypes.FITBIT.name());
		if (fitbitDeviceData.isPresent()) {
			connectedDeviceDetails.setLastSyncedTime(fitbitDeviceData.get().getLastSyncedTime());
			connectedDeviceDetails.setDeviceConnectedTime(fitbitDeviceData.get().getConnectionTime());
			connectedDeviceDetails.setDeviceDisconnectedTime(fitbitDeviceData.get().getDisconnectionTime());
			connectedDeviceDetails.setStatus(fitbitDeviceData.get().getStatus());
		}
		connectedDeviceDetailsList.add(connectedDeviceDetails);

		connectedDeviceDetails = new ConnectedDeviceDetails();
		Optional<AppleWatch> appleWatchData = appleWatchRepository.findByUserIdAndOrderBy(userId);
		connectedDeviceDetails.setDeviceName(DeviceTypes.APPLE_WATCH.name());
		if (appleWatchData.isPresent()) {
			connectedDeviceDetails.setLastSyncedTime(appleWatchData.get().getLastSyncedTime());
			connectedDeviceDetails.setDeviceConnectedTime(appleWatchData.get().getConnectionTime());
			connectedDeviceDetails.setDeviceDisconnectedTime(appleWatchData.get().getDisconnectionTime());
			connectedDeviceDetails.setStatus(appleWatchData.get().getStatus());
		}
		connectedDeviceDetailsList.add(connectedDeviceDetails);

		connectedDeviceDetails = new ConnectedDeviceDetails();
		Optional<Garmin> garminData = garminRepository.findByUserIdAndOrderBy(userId);
		connectedDeviceDetails.setDeviceName(DeviceTypes.GARMIN.name());
		if (garminData.isPresent()) {
			connectedDeviceDetails.setLastSyncedTime(garminData.get().getLastSyncedTime());
			connectedDeviceDetails.setDeviceConnectedTime(garminData.get().getConnectionTime());
			connectedDeviceDetails.setDeviceDisconnectedTime(garminData.get().getDisconnectionTime());
			connectedDeviceDetails.setStatus(garminData.get().getStatus());
		}
		connectedDeviceDetailsList.add(connectedDeviceDetails);

		UserHealthFileConnectedDeviceDTO userHealthFileConnectedDeviceDTO = UserHealthFileConnectedDeviceDTO.builder()
				.connectedDeviceDetails(connectedDeviceDetailsList).build();
		return userHealthFileConnectedDeviceDTO;
	}

}
