package com.sportstech.healthfile.controller.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricsGraphResponseDTO {

	private List<GraphFilterDTO> graphData;

	private Object totalValue;

	private String totalValueUnit;

	private String range;

	@Builder.Default
	private String rangeText = "Average";

	private Object minValue;

	private Object maxValue;

	private Map<String, Object> otherAttributes;

	private SleepValueUnitDTO sleepValue;

}
