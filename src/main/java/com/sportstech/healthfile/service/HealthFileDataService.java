package com.sportstech.healthfile.service;

import org.springframework.data.domain.Page;

import com.sportstech.config.request.filter.SptRsqlArgs;
import com.sportstech.model.healthfile.HealthFileData;

public interface HealthFileDataService {

	Page<HealthFileData> find(SptRsqlArgs args);

	public Page<HealthFileData> findHealthFileDataFromHealthConnect(SptRsqlArgs args);

}
