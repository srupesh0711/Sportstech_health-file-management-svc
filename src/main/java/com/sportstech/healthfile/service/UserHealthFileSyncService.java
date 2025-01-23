package com.sportstech.healthfile.service;

import java.util.List;

import com.sportstech.model.healthfile.UserHealthFileSync;

public interface UserHealthFileSyncService {

	UserHealthFileSync inititateSync();

	void readTempStorage(Long userId, List<String> dates, List<String> sources);

	void clearTempStorage(Long userId, List<String> dates, List<String> sources);

}
