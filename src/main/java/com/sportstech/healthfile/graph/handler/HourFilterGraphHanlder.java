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

import org.springframework.stereotype.Component;

import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.GraphFilterDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.summarised.MinutelySummarisedHealthFileData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class HourFilterGraphHanlder extends AbstractFilterGraphHandler {

	@Override
	public boolean supports(MetricsGraphRequestDTO data) {
		return "HOUR".equalsIgnoreCase(data.getFilter());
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
			data.setFrom(Instant.ofEpochSecond(data.getTo()).minus(1, ChronoUnit.HOURS).getEpochSecond());
		}
		LocalTimeResponseDTO currentTimeResponse = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDateTime userCurrentTime = currentTimeResponse.getLocalDateTime().truncatedTo(ChronoUnit.MINUTES).plus(5,
				ChronoUnit.MINUTES);

		LocalTimeResponseDTO fromResponse = metricsUtil.getLocalTime(data.getFrom(), timeZone);
		LocalTimeResponseDTO toResponse = metricsUtil.getLocalTime(data.getTo(), timeZone);
		LocalDateTime fromDate = fromResponse.getLocalDateTime().truncatedTo(ChronoUnit.HOURS);
		LocalDateTime toDate = toResponse.getLocalDateTime().truncatedTo(ChronoUnit.HOURS);
		log.info("Time from:{}, to:{}, fromDate:{}, toDate:{}, graphRange:{}", data.getFrom(), data.getTo(), fromDate,
				toDate, graphRange);
		toDate = graphRange.isBlank() ? toDate : toDate.plusHours(1);
		graphRange = graphRange.isBlank() ? getCustomDateFormat(fromDate) : graphRange;
		log.info("Time 2 toDate:{}, graphRange:{}", toDate, graphRange);

		List<MinutelySummarisedHealthFileData> listSummarisedData = minutelySummarisedHealthFileDataRepository
				.findByUserAndBetweenDate(userId, fromDate, toDate);
		List<GraphFilterDTO> graphPlots = new ArrayList<GraphFilterDTO>();

		Map<LocalDateTime, MinutelySummarisedHealthFileData> dataMap = new HashMap<>();
		for (MinutelySummarisedHealthFileData summarised : listSummarisedData) {
			dataMap.put(summarised.getLocalDateTime(), summarised);
		}
		Object previousValue = 0;
		LocalDateTime currentTime = fromDate;
		while (currentTime.isBefore(toDate)) {
			MinutelySummarisedHealthFileData summarised = dataMap.get(currentTime);
			Object value = (summarised != null) ? getMetricsValue(data.getMetric(), summarised) : 0;
			if (currentTime.isBefore(userCurrentTime) // not for the future date
					&& ("BMI".equalsIgnoreCase(data.getMetric()) || "WEIGHT".equalsIgnoreCase(data.getMetric()))) {
				if (isZero(value)) {
					value = previousValue;
				}
				previousValue = value;
			}
			String graphTime = getHourRepresentation(currentTime, language);
			GraphFilterDTO plot = GraphFilterDTO.builder().filter(data.getFilter()).graphTimeRange("MINUTELY")
					.metricValue(data.getMetric()).value(value).dateTime(currentTime).graphTime(graphTime).build();
			graphPlots.add(plot);
			currentTime = currentTime.plus(5, ChronoUnit.MINUTES);
		}

		MetricsGraphResponseDTO requestDTO = buildGraphData(graphPlots, data.getMetric(), timeZone, graphRange,
				data.getFilter());

		return requestDTO;

	}

	private static String getHourRepresentation(LocalDateTime dateTime, String language) {
		Locale locale = new Locale(language);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a", locale); // 12-hour clock with AM/PM
		return dateTime.format(formatter).toUpperCase();
	}

}
