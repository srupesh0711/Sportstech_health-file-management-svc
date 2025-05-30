package com.sportstech.healthfile.service.impl;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sportstech.config.model.Event;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.config.util.KafkaUtil;
import com.sportstech.healthfile.repository.BMIRepository;
import com.sportstech.healthfile.repository.OtherMetricsRepository;
import com.sportstech.healthfile.service.BMIService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.BMI;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.healthfile.kafka.SummarisedEventData;
import com.sportstech.model.library.healthfile.OtherMetricsEnum;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class BMIServiceImpl implements BMIService {

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Value("${kafka.topic.health.file.summarised.data.processor}")
	private String healthFileSummarisedDataProcessorTopic;

	@Autowired
	private BMIRepository bmiRepository;

	@Autowired
	private OtherMetricsRepository otherMetricsRepository;

	@Autowired
	private MetricsUtil metricsUtil;

	@Autowired
	private KafkaUtil kafkaUtil;

	@Override
	public BMI saveOrUpdateBMI(BMI bmi) {
		double height = bmi.getHeight();
		if (height != 0.0) {
				Long userId = AuthUtil.getUserPrincipal().getUserId();
				String userTimeZone = AuthUtil.getUserPrincipal().getTimeZone() != null
						? AuthUtil.getUserPrincipal().getTimeZone()
						: timeZoneOfEuropeBerlin;
				log.info("BMI : userId:{}, timeZone:{}", userId, userTimeZone);

				log.info(" Local time instant epoch: {}", Instant.now().getEpochSecond());
				LocalTimeResponseDTO localTimeResponse = metricsUtil.getLocalTime(Instant.now().getEpochSecond(), userTimeZone);
				Date date = Date
						.from(localTimeResponse.getLocalDateTime().toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
				log.info(" date to be saved in the db: {}", date.toString());
				OtherMetricsEnum otherMetrics = otherMetricsRepository.getByValueBMI();

				double heightInMeters;
				double heightInCm;
				if ("feet".equalsIgnoreCase(bmi.getHeightUnit())) {
					// double feetPart = Math.floor(bmi.getHeight());
					// double inchesPart = (bmi.getHeight() - feetPart) * 12;
					// heightInMeters = metricsUtil.convertFeetAndInchesToMeters(feetPart,
					// inchesPart);
					heightInCm = bmi.getHeight() * 30.48; // 1 foot = 30.48 cm
					heightInMeters = heightInCm / 100.0;
				} else if ("cm".equalsIgnoreCase(bmi.getHeightUnit())) {
					heightInCm = bmi.getHeight();
					heightInMeters = heightInCm / 100.0;
				} else {
					throw new IllegalArgumentException("Unsupported height unit: " + bmi.getHeightUnit());
				}

				double weightInKg;
				if ("lbs".equalsIgnoreCase(bmi.getWeightUnit())) {
					weightInKg = metricsUtil.convertLbsToKg(bmi.getWeight());
				} else if ("kg".equalsIgnoreCase(bmi.getWeightUnit())) {
					weightInKg = bmi.getWeight();
				} else {
					throw new IllegalArgumentException("Unsupported weight unit: " + bmi.getWeightUnit());
				}

				double heightSquared = heightInMeters * heightInMeters;
				double calculatedBMI = weightInKg / heightSquared;
				calculatedBMI = Math.round(calculatedBMI * 100.0) / 100.0;

				Optional<BMI> existingBMIOpt = bmiRepository.findByUserIdAndDate(date, userId);
				if (existingBMIOpt.isPresent()) {
					BMI existingBMI = existingBMIOpt.get();
					existingBMI.setBmi(calculatedBMI);
					existingBMI.setOtherMetrics(otherMetrics);
					existingBMI.setWeight(weightInKg);
					existingBMI.setHeight(heightInCm);
					existingBMI.setAge(bmi.getAge());
					existingBMI.setGender(bmi.getGender());
					existingBMI.setRecordedDate(date);
					existingBMI.setHeightUnit("cm");
					existingBMI.setWeightUnit("kg");

					SummarisedEventData data = new SummarisedEventData();
					data.setSource("BMI");
					data.setSourceType("INTERNAL_LOG_METRICS");
					data.setBMI(calculatedBMI);
					data.setUserId(userId);
					data.setTime(Instant.now().getEpochSecond());
					data.setLocalTime(false);
					Event<SummarisedEventData> event = Event.<SummarisedEventData>builder().time(Instant.now())
							.token(AuthUtil.getAuthToken()).name("healthfile-summarised-internal-log-metrics-data").data(data).build();
					kafkaUtil.sendMessage(healthFileSummarisedDataProcessorTopic, data.getUserId().toString(), event);

					return bmiRepository.save(existingBMI);
				}

				BMI newBMI = BMI.builder().user(User.builder().id(userId).build()).otherMetrics(otherMetrics).bmi(calculatedBMI)
						.weight(weightInKg).height(heightInCm).gender(bmi.getGender()).age(bmi.getAge()).recordedDate(date)
						.heightUnit("cm").weightUnit("kg").build();

				SummarisedEventData data = new SummarisedEventData();
				data.setSource("BMI");
				data.setSourceType("INTERNAL_LOG_METRICS");
				data.setBMI(calculatedBMI);
				data.setUserId(userId);
				data.setTime(Instant.now().getEpochSecond());
				data.setLocalTime(false);
				Event<SummarisedEventData> event = Event.<SummarisedEventData>builder().time(Instant.now())
						.token(AuthUtil.getAuthToken()).name("healthfile-summarised-internal-log-metrics-data").data(data).build();
				kafkaUtil.sendMessage(healthFileSummarisedDataProcessorTopic, data.getUserId().toString(), event);

				return bmiRepository.save(newBMI);
			}
			return null;
	  }
}
