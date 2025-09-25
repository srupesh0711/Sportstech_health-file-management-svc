package com.sportstech.healthfile.graph.handler.sleep;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.GraphFilterDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphRequestDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.summarised.MonthlySummarisedHealthFileData;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SleepSixMonthFilterGraphHandler extends AbstractSleepFilterGraphHandler {

	@Override
	public boolean supports(MetricsGraphRequestDTO data) {
		return "SIX_MONTH".equalsIgnoreCase(data.getFilter());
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
			graphRange = "Current";
		} else if (Objects.isNull(data.getFrom())) {
			// cannot directly minus months from Instant
			LocalDateTime toLocalDateTime = LocalDateTime.ofEpochSecond(data.getTo(), 0, ZoneOffset.UTC);
			LocalDateTime fromLocalDateTime = toLocalDateTime.minus(1, ChronoUnit.MONTHS);
			long fromEpochSecond = fromLocalDateTime.toEpochSecond(ZoneOffset.UTC);
			data.setFrom(fromEpochSecond);
		}

		LocalTimeResponseDTO currentTimeResponse = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), timeZone);
		LocalDateTime userCurrentTime = currentTimeResponse.getLocalDateTime().with(TemporalAdjusters.firstDayOfMonth())
				.toLocalDate().atStartOfDay().plus(1, ChronoUnit.MONTHS);

		LocalTimeResponseDTO fromResponse = metricsUtil.getLocalTime(data.getFrom(), timeZone);
		LocalTimeResponseDTO toResponse = metricsUtil.getLocalTime(data.getTo(), timeZone);

		LocalDateTime startOfCurrentMonth = fromResponse.getLocalDateTime().with(TemporalAdjusters.firstDayOfMonth())
				.toLocalDate().atStartOfDay();
		LocalDateTime fromDate = startOfCurrentMonth.minusMonths(5);
		LocalDateTime toDate = toResponse.getLocalDateTime();
		log.info("Time from:{}, to:{}, fromDate:{}, toDate:{}, graphRange:{}", data.getFrom(), data.getTo(), fromDate,
				toDate, graphRange);
		toDate = graphRange.isBlank() ? toDate
				: toDate.with(TemporalAdjusters.firstDayOfNextMonth()).toLocalDate().atStartOfDay();
		graphRange = (new StringBuilder().append(getCustomDateFormat(fromDate)).append("-")
				.append(getCustomDateFormat(toDate)).toString());

		log.info("Time 2 toDate:{}, graphRange:{}", toDate, graphRange);

		List<MonthlySummarisedHealthFileData> summarisedDataList = monthlySummarisedHealthFileDataRepository
				.findByUserAndBetweenDate(userId, fromDate, toDate);

		List<GraphFilterDTO> graphPlots = new ArrayList<GraphFilterDTO>();
		Map<LocalDateTime, MonthlySummarisedHealthFileData> dataMap = new HashMap<>();
		for (MonthlySummarisedHealthFileData summarised : summarisedDataList) {
			dataMap.put(summarised.getLocalDateTime(), summarised);
		}
		Object previousValue = 0;
		LocalDateTime currentTime = fromDate;
		while (currentTime.isBefore(toDate)) {
			MonthlySummarisedHealthFileData summarised = dataMap.get(currentTime);
			Object value = (summarised != null) ? getMetricsValue(data.getMetric(), summarised) : 0;
			if (currentTime.isBefore(userCurrentTime) // not for the future date
					&& ("BMI".equalsIgnoreCase(data.getMetric()) || "WEIGHT".equalsIgnoreCase(data.getMetric()))) {
				if (isZero(value)) {
					value = previousValue;
				}
				previousValue = value;
			}
			String graphTime = getMonthAbbreviation(currentTime, language);

			GraphFilterDTO plot = GraphFilterDTO.builder().filter(data.getFilter()).graphTimeRange("MONTHLY")
					.metricValue(data.getMetric()).value(value).dateTime(currentTime).graphTime(graphTime).build();
			graphPlots.add(plot);
			currentTime = currentTime.plus(1, ChronoUnit.MONTHS);
		}

		MetricsGraphResponseDTO requestDTO = buildGraphData(graphPlots, data.getMetric(), timeZone, graphRange,
				data.getFilter());

		return requestDTO;

	}

	public String getMonthAbbreviation(LocalDateTime dateTime, String language) {
		Locale locale = new Locale(language);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM", locale);
		return dateTime.format(formatter);
	}

}
