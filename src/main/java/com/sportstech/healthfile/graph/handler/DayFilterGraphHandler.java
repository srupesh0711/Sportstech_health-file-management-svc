package com.sportstech.healthfile.graph.handler;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.GraphFilterDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.summarised.HourlySummarisedHealthFileData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DayFilterGraphHandler extends AbstractFilterGraphHandler {

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Override
	public boolean supports(MetricsGraphRequestDTO data) {
		return "DAY".equalsIgnoreCase(data.getFilter());
	}

	@Override
	public MetricsGraphResponseDTO handleUpdate(MetricsGraphRequestDTO data) {
		String graphRange = "";
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		String language = AuthUtil.getUserPrincipal().getLanguage();
		String timeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		log.info("Graph : userId:{}, timeZone:{}, metric:{}, filter:{}", userId, timeZone, data.getMetric(),
				data.getFilter());

		if (Objects.isNull(data.getFrom()) && Objects.isNull(data.getTo())) {
			data.setFrom(Instant.now().getEpochSecond());
			data.setTo(Instant.now().getEpochSecond());
			graphRange = "Today";
		} else if (Objects.isNull(data.getFrom())) {
			data.setFrom(Instant.ofEpochSecond(data.getTo()).minus(1, ChronoUnit.DAYS).getEpochSecond());
		}

		LocalTimeResponseDTO currentTimeResponse = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDateTime userCurrentTime = currentTimeResponse.getLocalDateTime().truncatedTo(ChronoUnit.HOURS).plus(1,
				ChronoUnit.HOURS);

		LocalTimeResponseDTO fromResponse = metricsUtil.getLocalTime(data.getFrom(), timeZone);
		LocalTimeResponseDTO toResponse = metricsUtil.getLocalTime(data.getTo(), timeZone);
		LocalDateTime fromDate = fromResponse.getLocalDateTime().truncatedTo(ChronoUnit.DAYS); // 12AM
		LocalDateTime toDate = toResponse.getLocalDateTime().truncatedTo(ChronoUnit.DAYS); // 12AM
		log.info("Time from:{}, to:{}, fromDate:{}, toDate:{}, graphRange:{}", data.getFrom(), data.getTo(), fromDate,
				toDate, graphRange);

		toDate = graphRange.isBlank() ? toDate : toDate.plusDays(1); // if 'to' was set as NOW() plus 1 day
		graphRange = graphRange.isBlank() ? getCustomDateFormat(fromDate) : graphRange;
		log.info("Time 2 toDate:{}, graphRange:{}", toDate, graphRange);

		List<HourlySummarisedHealthFileData> listSummarisedData = hourlySummarisedHealthFileDataRepository
				.findByUserAndBetweenDate(userId, fromDate, toDate);

		List<GraphFilterDTO> graphPlots = new ArrayList<GraphFilterDTO>();

		Map<LocalDateTime, HourlySummarisedHealthFileData> dataMap = new HashMap<>();
		for (HourlySummarisedHealthFileData summarised : listSummarisedData) {
			dataMap.put(summarised.getLocalDateTime(), summarised);
		}
		LocalDateTime currentTime = fromDate;
		Object previousValue = 0;
		while (currentTime.isBefore(toDate)) {
			HourlySummarisedHealthFileData summarised = dataMap.get(currentTime);
			Object value = (summarised != null) ? getMetricsValue(data.getMetric(), summarised) : 0;
			if (currentTime.isBefore(userCurrentTime) // not for the future date
					&& ("BMI".equalsIgnoreCase(data.getMetric()) || "WEIGHT".equalsIgnoreCase(data.getMetric()))) {
				if (isZero(value)) {
					value = previousValue;
				}
				previousValue = value;
			}
			String graphTime = getHourRepresentation(currentTime, language);
			GraphFilterDTO plot = GraphFilterDTO.builder().filter(data.getFilter()).graphTimeRange("HOURLY")
					.metricValue(data.getMetric()).value(value).dateTime(currentTime).graphTime(graphTime).build();
			graphPlots.add(plot);
			currentTime = currentTime.plus(1, ChronoUnit.HOURS);
		}

		MetricsGraphResponseDTO requestDTO = buildGraphData(graphPlots, data.getMetric(), timeZone, graphRange,
				data.getFilter());

		return requestDTO;

	}

	private static String getHourRepresentation(LocalDateTime dateTime, String language) {
		Locale locale = new Locale(language);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ha", locale); // 12-hour clock with AM/PM
		return dateTime.format(formatter).toUpperCase();
	}

}
