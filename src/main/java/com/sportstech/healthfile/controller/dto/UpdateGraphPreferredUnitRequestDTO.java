package com.sportstech.healthfile.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGraphPreferredUnitRequestDTO {

	private String metric;

	private String preferredUnit;

}
