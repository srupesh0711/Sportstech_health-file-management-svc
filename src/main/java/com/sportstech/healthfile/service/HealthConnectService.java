package com.sportstech.healthfile.service;

import java.util.Map;

import com.sportstech.healthfile.controller.dto.HealthAppConnectionDTO;
import com.sportstech.model.healthfile.HealthConnect;

public interface HealthConnectService {

	String connectDevice(HealthAppConnectionDTO req);

	String disconnectDevice(HealthAppConnectionDTO req);

	public HealthConnect findHealtConnect();

	public HealthConnect updateData(Map<String, Object> requestBody);

}
