package com.sportstech.healthfile.graph.handler;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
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
import com.sportstech.model.healthfile.summarised.DailySummarisedHealthFileData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class WeekFilterGraphHandler extends AbstractFilterGraphHandler {

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Override
	public boolean supports(MetricsGraphRequestDTO data) {
		return "WEEK".equalsIgnoreCase(data.getFilter());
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
			graphRange = "This week";
		} else if (Objects.isNull(data.getFrom())) {
			data.setFrom(Instant.ofEpochSecond(data.getTo()).minus(7, ChronoUnit.DAYS).getEpochSecond());
		}

		LocalTimeResponseDTO currentTimeResponse = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDateTime userCurrentTime = currentTimeResponse.getLocalDateTime().truncatedTo(ChronoUnit.DAYS).plus(1,
				ChronoUnit.DAYS);

		LocalTimeResponseDTO fromResponse = metricsUtil.getLocalTime(data.getFrom(), timeZone);
		LocalTimeResponseDTO toResponse = metricsUtil.getLocalTime(data.getTo(), timeZone);
		LocalDateTime fromDate = fromResponse.getLocalDateTime().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
				.withHour(0).withMinute(0).withSecond(0).withNano(0); // start of the week
		LocalDateTime toDate = toResponse.getLocalDateTime();
		log.info("Time from:{}, to:{}, fromDate:{}, toDate:{}, graphRange:{}", data.getFrom(), data.getTo(), fromDate,
				toDate, graphRange);
		toDate = graphRange.isBlank() ? toDate
				: toDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).withHour(23).withMinute(59).withSecond(59)
						.withNano(999999999);
		graphRange = graphRange.isBlank()
				? (new StringBuilder().append(getCustomDateFormat(fromDate)).append("-").append(getCustomDateFormat(toDate))
						.toString())
				: graphRange;
		log.info("Time 2 toDate:{}, graphRange:{}", toDate, graphRange);

		List<DailySummarisedHealthFileData> listSummarisedData = dailySummarisedHealthFileDataRepository
				.findByUserAndBetweenDate(userId, fromDate, toDate);

		List<GraphFilterDTO> graphPlots = new ArrayList<GraphFilterDTO>();
		Map<LocalDateTime, DailySummarisedHealthFileData> dataMap = new HashMap<>();
		for (DailySummarisedHealthFileData summarised : listSummarisedData) {
			dataMap.put(summarised.getLocalDateTime(), summarised);
		}
		Object previousValue = 0;
		LocalDateTime currentTime = fromDate;
		while (currentTime.isBefore(toDate)) {
			DailySummarisedHealthFileData summarised = dataMap.get(currentTime);
			Object value = (summarised != null) ? getMetricsValue(data.getMetric(), summarised) : 0;
			if (currentTime.isBefore(userCurrentTime) // not for the future date
					&& ("BMI".equalsIgnoreCase(data.getMetric()) || "WEIGHT".equalsIgnoreCase(data.getMetric()))) {
				if (isZero(value)) {
					value = previousValue;
				}
				previousValue = value;
			}
			String graphTime = getWeekdayAbbreviation(currentTime, language);

			// if ("SLEEP".equalsIgnoreCase(data.getMetric())) {
			// value = 8;
			// }

			GraphFilterDTO plot = GraphFilterDTO.builder().filter(data.getFilter()).graphTimeRange("DAILY")
					.metricValue(data.getMetric()).value(value).dateTime(currentTime).graphTime(graphTime).build();
			graphPlots.add(plot);
			currentTime = currentTime.plus(1, ChronoUnit.DAYS);
		}

		MetricsGraphResponseDTO requestDTO = buildGraphData(graphPlots, data.getMetric(), timeZone, graphRange,
				data.getFilter());

		return requestDTO;
	}

	public String getWeekdayAbbreviation(LocalDateTime dateTime, String language) {
		Locale locale = new Locale(language);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("E", locale);
		return dateTime.format(formatter);
	}

}
