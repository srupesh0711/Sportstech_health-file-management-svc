package com.sportstech.healthfile.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.sportstech.config.util.AuthUtil;
import com.sportstech.healthfile.repository.GoalRepository;
import com.sportstech.healthfile.repository.UserGoalRepository;
import com.sportstech.model.healthfile.UserGoal;
import com.sportstech.model.healthfile.dto.LocalTimeResponseDTO;
import com.sportstech.model.library.healthfile.GoalEnum;
import com.sportstech.model.user.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MetricsUtil {

	@Autowired
	private UserGoalRepository userGoalRepository;

	@Autowired
	private GoalRepository goalRepository;

	public LocalTimeResponseDTO getLocalTime(Long epochSec, String timeZone) {
		log.info("MetricsUtil :: epochSec : {}, timeZone : {}", epochSec, timeZone);
		Instant instant = Instant.ofEpochSecond(epochSec);
		ZoneId zoneId = ZoneId.of(timeZone);
		ZonedDateTime zonedLocalTime = instant.atZone(zoneId);
		Instant zonedInstant = zonedLocalTime.toInstant();
		Date date = Date.from(zonedInstant);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss z");
		String localtime = zonedLocalTime.format(formatter);
		log.info("MetricsUtil :: LocalDateTime :: {} , FormattedLocalTIme : {} , zoneLocalTime : {}", localtime,
				zonedLocalTime.toLocalDateTime(), zonedLocalTime);
		LocalTimeResponseDTO response = LocalTimeResponseDTO.builder().date(date).formattedTime(localtime)
				.localDateTime(zonedLocalTime.toLocalDateTime()).build();
		return response;
	}

	public void prepareUserGoals(Long userId, LocalTimeResponseDTO localTimeResponse, CountDownLatch countDownLatch) {
		try {
			LocalDateTime startOfDay = localTimeResponse.getLocalDateTime().toLocalDate().atStartOfDay();
			List<UserGoal> userGoals = userGoalRepository.findByUserIdAndDate(userId, startOfDay);
			// TODO: Case when tomorrow a new goal gets added
			if (CollectionUtils.isEmpty(userGoals)) {
				Optional<LocalDateTime> latestLocalDateTimeOptional = userGoalRepository.getLatestLocalDateTime(userId);
				List<GoalEnum> defaultGoals = getGoalDetails();
				User user = User.builder().id(userId).build();

				List<UserGoal> newUserGoals = new ArrayList<>();

				if (latestLocalDateTimeOptional.isEmpty()) {
					newUserGoals = defaultGoals.stream().map(goal -> UserGoal.builder().active(true)
							.targetValue(goal.getDefaultValue()).goal(goal).user(user).localDateTime(startOfDay).build())
							.collect(Collectors.toList());
				} else {
					Map<String, UserGoal> prevGoalMap = userGoalRepository
							.findByUserIdAndDate(userId, latestLocalDateTimeOptional.get()).stream()
							.collect(Collectors.toMap(goal -> goal.getGoal().getValue(), Function.identity()));

					LocalDateTime latestLocalDateTime = latestLocalDateTimeOptional.get();

					while (latestLocalDateTime.until(startOfDay, ChronoUnit.DAYS) > 0) {

						final LocalDateTime nextDayFromLatestDay = latestLocalDateTime.plusDays(1L);
						List<UserGoal> goalsForTheDay = defaultGoals.stream().map(goal -> {
							UserGoal prevGoal = prevGoalMap.get(goal.getValue());
							return UserGoal.builder().active(true)
									.targetValue(Objects.isNull(prevGoal) ? goal.getDefaultValue() : prevGoal.getTargetValue()).goal(goal)
									.user(user).localDateTime(nextDayFromLatestDay).build();
						}).collect(Collectors.toList());

						newUserGoals.addAll(goalsForTheDay);

						latestLocalDateTime = nextDayFromLatestDay;

					}

				}

				userGoalRepository.saveAll(newUserGoals);
			}
		} catch (Exception e) {
			log.error("Exception occured while creating Goals for user " + userId, e);
		} finally {
			log.info("Goals prepared: {}", userId);
			countDownLatch.countDown();
		}
	}

	public List<UserGoal> getUserGoals(Long userId) {
		List<UserGoal> userGoals = new ArrayList<>();
		LocalTimeResponseDTO localTimeResponse = getLocalTime(Instant.now().getEpochSecond(),
				AuthUtil.getUserPrincipal().getTimeZone());
		LocalDateTime startOfDay = localTimeResponse.getLocalDateTime().toLocalDate().atStartOfDay();
		userGoals = userGoalRepository.findByUserIdAndDate(userId, startOfDay);
		return userGoals;
	}

	public Number getTotalGoalTarget(Long userId, Long goalEnumId, LocalDateTime toDate, Long numberOfDays) {
		log.info("getTotalGoalTarget: userId: {} goalEnumId: {} toDate:{} fromDate: {}", userId, goalEnumId, toDate,
				toDate.minusDays(numberOfDays));
		Double totalGoalTarget = userGoalRepository.getTotalGoalTargetBetweenRange(userId, goalEnumId,
				toDate.minusDays(numberOfDays), toDate);
		if (Objects.isNull(totalGoalTarget)) {
			log.info("null total goal");
			return 0;
		}
		return totalGoalTarget - totalGoalTarget.longValue() > 0.0 ? totalGoalTarget : totalGoalTarget.longValue();
	}

	private List<GoalEnum> getGoalDetails() {
		Sort sort = Sort.by(Sort.Order.asc("index"));
		return goalRepository.findAll(sort);
	}

	public String formattedDate(LocalDateTime dateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		return dateTime.format(formatter);
	}

	public double convertFeetAndInchesToMeters(double feet, double inches) {
		double totalInches = (feet * 12) + inches;
		double totalCentimeters = totalInches * 2.54;
		return totalCentimeters / 100.0;
	}

	public double convertLbsToKg(double lbs) {
		return lbs * 0.453592; // 1 lb = 0.453592 kg
	}

}
