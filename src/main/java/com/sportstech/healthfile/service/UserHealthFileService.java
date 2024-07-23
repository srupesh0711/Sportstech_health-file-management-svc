package com.sportstech.healthfile.service;

import com.sportstech.healthfile.controller.dto.UserHealthFileConnectedDeviceDTO;

public interface UserHealthFileService {

	UserHealthFileConnectedDeviceDTO getUserHealthFileConnectedDevice(Long userId);

}
