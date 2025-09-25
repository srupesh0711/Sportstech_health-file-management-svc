package com.sportstech.healthfile.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SleepValueUnitDTO {

	@Builder.Default
	private Object hourValue = 0;

	@Builder.Default
	private String hourUnit = "hr";

	@Builder.Default
	private Object minValue = 0;

	@Builder.Default
	private String minUnit = "min";

}
