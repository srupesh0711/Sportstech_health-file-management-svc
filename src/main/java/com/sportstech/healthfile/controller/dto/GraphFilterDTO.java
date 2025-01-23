package com.sportstech.healthfile.controller.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.sportstech.config.serializer.LocalDateTimeDeserializer;
import com.sportstech.config.serializer.LocalDateTimeSerializer;
import com.sportstech.model.healthfile.dto.SleepDataDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphFilterDTO {

	private String metricValue;

	@Builder.Default
	private Object value = 0;

	// @Builder.Default
	// private List<GraphBoundDTO> graphBoundList = new ArrayList<>();

	@Builder.Default
	private List<SleepDataDTO> sleepData = new ArrayList<>();

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	private LocalDateTime dateTime;

	private String graphTime;

	private String graphTimeRange;

	private String filter;

}
