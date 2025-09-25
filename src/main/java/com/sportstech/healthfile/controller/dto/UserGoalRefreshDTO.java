package com.sportstech.healthfile.controller.dto;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.sportstech.config.serializer.InstantMillisecondDeserializer;
import com.sportstech.config.serializer.InstantMillisecondSerializer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserGoalRefreshDTO {

	List<UserGoalDataDTO> userGoals;

	@Builder.Default
	@JsonSerialize(using = InstantMillisecondSerializer.class)
	@JsonDeserialize(using = InstantMillisecondDeserializer.class)
	private Instant lastSyncedTime = Instant.now();

	@Builder.Default
	private String syncStatus = "COMPLETED";

	private String healthApp;

	@Builder.Default
	private boolean healthAppConnected = false;

	@Builder.Default
	private boolean healthConnect = false;

	@Builder.Default
	private boolean syncEnabled = true;

}
