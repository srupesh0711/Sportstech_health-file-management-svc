package com.sportstech.healthfile.service;

import java.util.Map;

import com.sportstech.healthfile.controller.dto.HealthAppConnectionDTO;
import com.sportstech.model.healthfile.AppleHealthApp;

public interface AppleHealthAppService {

	String connectDevice(HealthAppConnectionDTO req);

	String disconnectDevice(HealthAppConnectionDTO req);

	String deactivateDevice(HealthAppConnectionDTO req);

	AppleHealthApp findHealthApp();

	AppleHealthApp updateData(Map<String, Object> requestBody);

}
