package com.sportstech.healthfile.graph.handler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.sportstech.config.dto.UserPrincipal;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.controller.dto.GraphFilterDTO;
import com.sportstech.healthfile.controller.dto.MetricsGraphResponseDTO;
import com.sportstech.healthfile.controller.dto.MetricsTranslationDTO;
import com.sportstech.healthfile.controller.dto.SleepValueUnitDTO;
import com.sportstech.healthfile.controller.dto.SummarisedMetricsDTO;
import com.sportstech.healthfile.repository.BMIClassificationRepository;
import com.sportstech.healthfile.repository.DailySummarisedHealthFileDataRepository;
import com.sportstech.healthfile.repository.HourlySummarisedHealthFileDataRepository;
import com.sportstech.healthfile.repository.MinutelySummarisedHealthFileDataRepository;
import com.sportstech.healthfile.repository.MonthlySummarisedHealthFileDataRepository;
import com.sportstech.healthfile.repository.UserOtherMetricsRepository;
import com.sportstech.healthfile.repository.WeeklySummarisedHealthFileDataRepository;
import com.sportstech.healthfile.service.GraphHandler;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.summarised.DailySummarisedHealthFileData;
import com.sportstech.model.healthfile.summarised.MetricsBase;
import com.sportstech.model.library.healthfile.BMIClassification;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractFilterGraphHandler implements GraphHandler {

	@Value("${default.time.zone.berlin}")
	protected String timeZoneOfEuropeBerlin;

	@Autowired
	protected MetricsUtil metricsUtil;

	@Autowired
	protected MinutelySummarisedHealthFileDataRepository minutelySummarisedHealthFileDataRepository;

	@Autowired
	protected HourlySummarisedHealthFileDataRepository hourlySummarisedHealthFileDataRepository;

	@Autowired
	protected DailySummarisedHealthFileDataRepository dailySummarisedHealthFileDataRepository;

	@Autowired
	protected WeeklySummarisedHealthFileDataRepository weeklySummarisedHealthFileDataRepository;

	@Autowired
	protected MonthlySummarisedHealthFileDataRepository monthlySummarisedHealthFileDataRepository;

	@Autowired
	protected BMIClassificationRepository bmiClassificationRepository;

	@Autowired
	protected UserOtherMetricsRepository userOtherMetricsRepository;

	public <T extends MetricsBase> Object getMetricsValue(String activity, T data) {
		switch (activity) {
			case "DURATION":
				return data.getDuration();
			case "CALORIES":
				return (data.getCalories() != null) ? Math.round(data.getCalories()) : 0;
			case "STEPS":
				return data.getSteps();
			case "DISTANCE":
				return data.getDistance();
			case "HEART_RATE":
				return (data.getHeartRate() != null) ? Math.round(data.getHeartRate()) : 0;
			case "HEART_RATE_VARIABILITY":
				return (data.getHeartRateVariability() != null) ? Math.round(data.getHeartRateVariability()) : 0;
			case "RESTING_HEART_RATE":
				return (data.getRestingHeartRate() != null) ? Math.round(data.getRestingHeartRate()) : 0;
			case "SLEEP":
				return data.getSleep();
			case "BMI":
				return data.getBMI();
			case "WEIGHT":
				return data.getWeight();
			default:
				log.error("no match found for getMetricsValue");
				return 0;
		}
	}

	public Object getMetricsSummarisedAvgDTOValue(String activity, SummarisedMetricsDTO data) {
		switch (activity) {
			case "DURATION":
				return data.getDuration();
			case "CALORIES":
				return (data.getCalories() != null) ? Math.round(data.getCalories()) : 0;
			case "STEPS":
				return data.getSteps();
			case "DISTANCE":
				return data.getDistance();
			case "HEART_RATE":
				return (data.getHeartRate() != null) ? Math.round(data.getHeartRate()) : 0;
			case "HEART_RATE_VARIABILITY":
				return (data.getHeartRateVariability() != null) ? Math.round(data.getHeartRateVariability()) : 0;
			case "RESTING_HEART_RATE":
				return (data.getRestingHeartRate() != null) ? Math.round(data.getRestingHeartRate()) : 0;
			case "SLEEP":
				return data.getSleep();
			case "BMI":
				return data.getBMI();
			case "WEIGHT":
				return data.getWeight();
			default:
				log.error("no match found for getMetricsValue");
				return 0;
		}
	}

	public MetricsTranslationDTO getMetricsTranslation(String activity, String language) {
		MetricsTranslationDTO.MetricsTranslationDTOBuilder dtoBuilder = MetricsTranslationDTO.builder();

		switch (activity) {
			case "DURATION":
				dtoBuilder.unit("min").rangeText("de".equalsIgnoreCase(language) ? "Workoutdauer" : "Average");
				break;
			case "CALORIES":
				dtoBuilder.unit("kcal").rangeText("de".equalsIgnoreCase(language) ? "Ø Kalorienverbrauch" : "Average");
				break;
			case "STEPS":
				dtoBuilder.unit("de".equalsIgnoreCase(language) ? "schritte" : "steps")
						.rangeText("de".equalsIgnoreCase(language) ? "Ø Schritte" : "Average");
				break;
			case "DISTANCE":
				dtoBuilder.unit("km").rangeText("de".equalsIgnoreCase(language) ? "Ø Distanz" : "Average");
				break;
			case "HEART_RATE":
				dtoBuilder.unit("bpm").rangeText("de".equalsIgnoreCase(language) ? "Ø Herzfrequenz" : "Average");
				break;
			case "HEART_RATE_VARIABILITY":
				dtoBuilder.unit("bpm").rangeText("de".equalsIgnoreCase(language) ? "Ø Herzfrequenzvariabilität" : "Average");
				break;
			case "RESTING_HEART_RATE":
				dtoBuilder.unit("bpm").rangeText("de".equalsIgnoreCase(language) ? "Ø Ruheherzfrequenz" : "Average");
				break;
			case "SLEEP":
				dtoBuilder.unit("de".equalsIgnoreCase(language) ? "Std." : "Hrs")
						.rangeText("de".equalsIgnoreCase(language) ? "Ø Schlafdauer" : "Average");
				break;
			case "BMI":
				dtoBuilder.unit("").rangeText("de".equalsIgnoreCase(language) ? "Aktueller BMI" : "Current BMI");
				break;
			case "WEIGHT":
				dtoBuilder.unit("kg").rangeText("de".equalsIgnoreCase(language) ? "" : "");
				break;
			default:
				log.error("No match found for getMetricsTranslation: {}", activity);
				dtoBuilder.unit("null").rangeText("null");
		}
		return dtoBuilder.build();
	}

	public static String getCustomDateFormat(LocalDateTime dateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy");
		return dateTime.format(formatter);
	}

	public static String getCustomDateYearFormat(LocalDateTime dateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy");
		return dateTime.format(formatter);
	}

	public Object getAverageValue(List<GraphFilterDTO> graphPlots, String metricValue, String filter) {
		List<BigDecimal> values = graphPlots.stream().map(plot -> new BigDecimal(plot.getValue().toString()))
				.filter(value -> BigDecimal.ZERO.compareTo(value) != 0).collect(Collectors.toList());
		Set<String> totalMetrics = Set.of("DURATION", "CALORIES", "DISTANCE", "STEPS", "SLEEP", "WEIGHT");
		if (!"BMI".contains(metricValue) && ("SIX_MONTH".equalsIgnoreCase(filter) || "YEAR".equalsIgnoreCase(filter))) {
			log.info("month range");
			List<GraphFilterDTO> nonZeroPlots = graphPlots.stream().filter(
					plot -> plot.getValue() != null && BigDecimal.ZERO.compareTo(new BigDecimal(plot.getValue().toString())) != 0)
					.collect(Collectors.toList());

			List<BigDecimal> valuesFromRepo = nonZeroPlots.stream().map(plot -> {
				log.info("plot datetime: {}, {}", plot.getDateTime(),
						plot.getDateTime().with(TemporalAdjusters.lastDayOfMonth()).withHour(23).withMinute(59).withSecond(59));
				SummarisedMetricsDTO data = dailySummarisedHealthFileDataRepository.findSummarisedAvgBetweenDate(
						AuthUtil.getUserPrincipal().getUserId(), plot.getDateTime(),
						plot.getDateTime().with(TemporalAdjusters.lastDayOfMonth()).withHour(23).withMinute(59).withSecond(59));
				Object metricVal = getMetricsSummarisedAvgDTOValue(metricValue, data);
				log.info("avg metric value : {}", metricVal);
				return metricVal != null ? new BigDecimal(metricVal.toString()) : BigDecimal.ZERO;
			}).collect(Collectors.toList());

			return valuesFromRepo.isEmpty() ? BigDecimal.ZERO
					: valuesFromRepo.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
							.divide(new BigDecimal(valuesFromRepo.size()), 2, RoundingMode.HALF_UP);

		}
		log.info("not month range");
		if (totalMetrics.contains(metricValue)) {
			return CollectionUtils.isNotEmpty(values) ? values.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
					.divide(new BigDecimal(values.size()), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
		} else if ("BMI".contains(metricValue)) {
			return values.stream().filter(value -> value != null && BigDecimal.ZERO.compareTo(value) != 0)
					.reduce((first, second) -> second) // Get the last element
					.orElse(BigDecimal.ZERO);
		} else {
			return values.isEmpty() ? BigDecimal.ZERO
					: values.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(values.size()), 2,
							RoundingMode.HALF_UP);
		}
	}

	public MetricsGraphResponseDTO buildGraphData(List<GraphFilterDTO> graphPlots, String metric, String timeZone,
			String graphRange, String filter) {
		Map<String, Object> otherAttributes = new HashMap<String, Object>();
		MetricsTranslationDTO metricsTranslationDTO = getMetricsTranslation(metric,
				AuthUtil.getUserPrincipal().getLanguage());
		Object totalValue = getAverageValue(graphPlots, metric, filter);
		List<BigDecimal> values = graphPlots.stream().filter(plot -> plot.getValue() != null)
				.map(plot -> new BigDecimal(plot.getValue().toString())).collect(Collectors.toList());
		BigDecimal minValue = values.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
		BigDecimal maxValue = values.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
		BigDecimal startValue = values.stream().filter(value -> value != null && BigDecimal.ZERO.compareTo(value) != 0)
				.findFirst().orElse(BigDecimal.ZERO);
		// Find the last non-null, non-zero value
		BigDecimal endValue = values.stream().filter(value -> value != null && BigDecimal.ZERO.compareTo(value) != 0)
				.reduce((first, second) -> second) // Get the last element
				.orElse(BigDecimal.ZERO);

		// starting non zero value date
		LocalDateTime startDateTime = null;
		Optional<GraphFilterDTO> startPlot = graphPlots.stream().filter(
				plot -> plot.getValue() != null && BigDecimal.ZERO.compareTo(new BigDecimal(plot.getValue().toString())) != 0)
				.findFirst();
		if (startPlot.isPresent()) {
			startDateTime = startPlot.get().getDateTime();
		}
		log.info("Non zero start value date : {}", startDateTime);
		if ("BMI".equalsIgnoreCase(metric)) {
			Double bmiValue;
			if (totalValue instanceof BigDecimal) {
				bmiValue = ((BigDecimal) totalValue).doubleValue();
			} else if (totalValue instanceof Double) {
				bmiValue = (Double) totalValue;
			} else {
				throw new IllegalArgumentException("Unsupported type for totalValue: " + totalValue.getClass().getName());
			}
			BMIClassification classification = bmiClassificationRepository.findByBMI(bmiValue)
					.orElse(new BMIClassification());
			Map<String, Object> bmiAttributes = new HashMap<String, Object>();
			bmiAttributes.put("metricValue", classification.getValue());
			bmiAttributes.put("min", classification.getMin());
			bmiAttributes.put("max", classification.getMax());
			bmiAttributes.put("displayName", classification.getDisplayName());
			otherAttributes.put("bmi", bmiAttributes);
		} else if ("WEIGHT".equalsIgnoreCase(metric)) {
			Map<String, Object> weightAttributes = new HashMap<String, Object>();
			Map<String, Object> startValueAttr = new HashMap<String, Object>();
			String language = AuthUtil.getUserPrincipal().getLanguage();

			startValueAttr.put("displayName", "de".equalsIgnoreCase(language) ? "Startgewicht" : "Starting Weight");
			startValueAttr.put("value", startValue != null ? startValue : BigDecimal.ZERO);
			Map<String, Object> endValueAttr = new HashMap<String, Object>();
			endValueAttr.put("displayName", "de".equalsIgnoreCase(language) ? "Aktuelles Gewicht" : "Latest Weight");
			endValueAttr.put("value", endValue != null ? endValue : BigDecimal.ZERO);
			Map<String, Object> changeValueAttr = new HashMap<String, Object>();
			changeValueAttr.put("displayName", "de".equalsIgnoreCase(language) ? "Veränderung" : "Change");
			changeValueAttr.put("value",
					(endValue != null && startValue != null) ? startValue.subtract(endValue) : BigDecimal.ZERO);
			weightAttributes.put("startValue", startValueAttr);
			weightAttributes.put("endValue", endValueAttr);
			weightAttributes.put("changeValue", changeValueAttr);
			UserPrincipal userPrincipal = AuthUtil.getUserPrincipal();
			String userPreferredUnit = userOtherMetricsRepository.getPreferredUnit(userPrincipal.getUserId());
			Map<String, String> preferredUnit = new HashMap<String, String>();
			preferredUnit.put("display", userPreferredUnit);
			preferredUnit.put("value", userPreferredUnit);
			weightAttributes.put("preferredUnit", preferredUnit);
			log.info("weightAttributes : {}", weightAttributes);
			Optional<DailySummarisedHealthFileData> dailyData = dailySummarisedHealthFileDataRepository
					.getLatestDailyData(AuthUtil.getUserPrincipal().getUserId());
			String lostSince = startDateTime != null ? getDateFormat(startDateTime) : null;
			String lostSinceText = "de".equalsIgnoreCase(language) ? "abgenommen seid " + lostSince
					: "Lost since " + lostSince;
			weightAttributes.put("startWeightDate", lostSince != null ? lostSinceText : null);
			weightAttributes.put("lastLogDate",
					dailyData.isPresent() ? dailyData.get().getLocalDateTime().toLocalDate().toString() : null);
			otherAttributes.put("weight", weightAttributes);
			metricsTranslationDTO.setUnit(userPreferredUnit);
		}

		SleepValueUnitDTO sleepValue = SleepValueUnitDTO.builder().hourValue(12).hourUnit("hr").minUnit("min").minValue(35)
				.build();

		return MetricsGraphResponseDTO.builder().graphData(graphPlots).totalValue(totalValue)
				.totalValueUnit(metricsTranslationDTO.getUnit()).range(graphRange).minValue(minValue).maxValue(maxValue)
				.otherAttributes(otherAttributes).rangeText(metricsTranslationDTO.getRangeText()).sleepValue(sleepValue)
				.build();
	}

	public boolean isZero(Object value) {
		if (value instanceof Number) {
			return ((Number) value).doubleValue() == 0.0;
		}
		return false;
	}

	private static String getDateFormat(LocalDateTime dateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
		String formattedDate = dateTime.format(formatter);
		return formattedDate;
	}

}
