package com.sportstech.healthfile.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricsGraphRequestDTO {

	private Long from;

	private Long to;

	private String filter;

	private String metric;

}
