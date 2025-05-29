package com.sportstech.healthfile.service.impl;

import java.sql.Date;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportstech.config.model.Event;
import com.sportstech.config.response.MobileResponseData;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.config.util.KafkaUtil;
import com.sportstech.healthfile.repository.BMIRepository;
import com.sportstech.healthfile.repository.OtherMetricsRepository;
import com.sportstech.healthfile.repository.UserMeasurementHistoryRepository;
import com.sportstech.healthfile.repository.UserRepository;
import com.sportstech.healthfile.repository.WeightRepository;
import com.sportstech.healthfile.service.WeightService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.BMI;
import com.sportstech.model.healthfile.Weight;
import com.sportstech.model.healthfile.kafka.SummarisedEventData;
import com.sportstech.model.library.healthfile.OtherMetricsEnum;
import com.sportstech.model.user.User;
import com.sportstech.model.user.enums.WeightUnit;
import com.sportstech.model.user.persona.UserMeasurementHistory;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WeightServiceImpl implements WeightService {

	@Value("${default.time.zone.berlin}")
	private String timeZoneOfEuropeBerlin;

	@Value("${kafka.topic.health.file.summarised.data.processor}")
	private String healthFileSummarisedDataProcessorTopic;

	@Autowired
	private WeightRepository weightRepository;

	@Autowired
	private BMIRepository bmiRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserMeasurementHistoryRepository userMeasurementHistoryRepository;

	@Autowired
	private OtherMetricsRepository otherMetricsRepository;

	@Autowired
	private MetricsUtil metricsUtil;

	@Autowired
	private KafkaUtil kafkaUtil;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private RestTemplate restTemplate;

	@Value("${app.health.file.bmi.url}")
	private String HEALTH_FILE_BMI_API;

	@Override
	public Weight saveOrUpdateWeight(Weight weight) {
		Long userId = AuthUtil.getUserPrincipal().getUserId();
		String userTimeZone = AuthUtil.getUserPrincipal().getTimeZone() != null ? AuthUtil.getUserPrincipal().getTimeZone()
				: timeZoneOfEuropeBerlin;
		log.info("weight : userId:{}, timeZone:{}", userId, userTimeZone);

		Date date = weight.getRecordedDate();
		OtherMetricsEnum otherMetrics = otherMetricsRepository.getByValueWeight();

		double weightInKg = "lbs".equalsIgnoreCase(weight.getWeightUnit()) ? metricsUtil.convertLbsToKg(weight.getWeight())
				: weight.getWeight();

		Optional<BMI> existingBMIOpt = bmiRepository.findByUserIdAndDate(date, userId);
		if (existingBMIOpt.isPresent()) {
			BMI bmi = new BMI();
		  bmi.setHeight(existingBMIOpt.get().getHeight());
		  bmi.setHeightUnit(existingBMIOpt.get().getHeightUnit());
		  bmi.setWeight(weightInKg);
		  bmi.setWeightUnit("KG");
		  String token = AuthUtil.getAuthToken();
		  
		  invokeHealthfileBmiAPI(token, bmi);
		}

		User user = userRepository.findById(userId).orElseThrow(() -> {
			throw new ResourceNotFoundException("User not found");
		});
		if (user != null) {
			user.setWeight(weightInKg);
			userRepository.save(user);
		} else {
			throw new RuntimeException("User not found with ID: " + userId);
		}

		UserMeasurementHistory history = new UserMeasurementHistory();
		history.setUser(User.builder().id(userId).build());
		history.setWeight(weightInKg);
		history.setWeightUnit(WeightUnit.KG);

		userMeasurementHistoryRepository.save(history);

		Optional<Weight> existingWeight = weightRepository.findByUserIdAndDate(date, userId);
		SummarisedEventData data = new SummarisedEventData();
		if (existingWeight.isPresent()) {
			Weight existing = existingWeight.get();
			existing.setUser(User.builder().id(userId).build());
			existing.setOtherMetrics(otherMetrics);
			existing.setWeight(weightInKg);
			existing.setWeightUnit("kg");
			existing.setBodyFat(weight.getBodyFat());
			existing.setRecordedDate(date);

			data.setSource("WEIGHT");
			data.setSourceType("INTERNAL_LOG_METRICS");
			data.setWeight(weightInKg);
			data.setUserId(userId);
			data.setLocalDateTime(date.toString());
			data.setLocalTime(true);
			Event<SummarisedEventData> event = Event.<SummarisedEventData>builder().time(Instant.now())
					.token(AuthUtil.getAuthToken()).name("healthfile-summarised-internal-log-metrics-data").data(data).build();
			kafkaUtil.sendMessage(healthFileSummarisedDataProcessorTopic, data.getUserId().toString(), event);

			return weightRepository.save(existing);
		} else {

			data.setSource("WEIGHT");
			data.setSourceType("INTERNAL_LOG_METRICS");
			data.setWeight(weightInKg);
			data.setUserId(userId);
			data.setLocalDateTime(date.toString());
			data.setLocalTime(true);
			Event<SummarisedEventData> event = Event.<SummarisedEventData>builder().time(Instant.now())
					.token(AuthUtil.getAuthToken()).name("healthfile-summarised-internal-log-metrics-data").data(data).build();
			kafkaUtil.sendMessage(healthFileSummarisedDataProcessorTopic, data.getUserId().toString(), event);

			weight.setUser(User.builder().id(userId).build());
			weight.setOtherMetrics(otherMetrics);
			weight.setWeight(weightInKg); // Save in kilograms
			weight.setWeightUnit("kg");
			weight.setRecordedDate(date);
			return weightRepository.save(weight);
		}
	}

	private MobileResponseData<BMI> invokeHealthfileBmiAPI(String internalToken, BMI rawBmi) {
		try {
			BMI bmi = objectMapper.convertValue(rawBmi, BMI.class);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setBearerAuth(internalToken);
			headers.setAccept(List.of(MediaType.APPLICATION_JSON));

			HttpEntity<BMI> request = new HttpEntity<>(bmi, headers);
			ResponseEntity<MobileResponseData<BMI>> response = restTemplate.exchange(HEALTH_FILE_BMI_API, HttpMethod.POST,
					request, new ParameterizedTypeReference<>() {});

			if (response.getStatusCode().is2xxSuccessful()) {
				return response.getBody();
			} else {
				log.error("BMI API call failed: {} – {}", response.getStatusCode(), response.getBody());
				throw new RuntimeException("Error saving BMI data");
			}
		} catch (Exception e) {
			log.error("Unexpected error while invoking BMI API", e);
			throw e;
		}
	}

}
