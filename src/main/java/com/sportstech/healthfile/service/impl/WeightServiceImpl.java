package com.sportstech.healthfile.service.impl;

import java.sql.Date;
import java.time.Instant;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sportstech.config.model.Event;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.config.util.KafkaUtil;
import com.sportstech.healthfile.repository.OtherMetricsRepository;
import com.sportstech.healthfile.repository.WeightRepository;
import com.sportstech.healthfile.service.WeightService;
import com.sportstech.healthfile.util.MetricsUtil;
import com.sportstech.model.healthfile.Weight;
import com.sportstech.model.healthfile.kafka.SummarisedEventData;
import com.sportstech.model.library.healthfile.OtherMetricsEnum;
import com.sportstech.model.user.User;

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
	private OtherMetricsRepository otherMetricsRepository;

	@Autowired
	private MetricsUtil metricsUtil;

	@Autowired
	private KafkaUtil kafkaUtil;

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

}
