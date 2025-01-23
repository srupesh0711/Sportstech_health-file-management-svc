package com.sportstech.healthfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.library.healthfile.BMIClassification;

public interface BMIClassificationRepository extends SportstechRepository<BMIClassification, Long> {

	@Query(value = "SELECT * FROM bmi_classification bc WHERE  :bmiValue BETWEEN bc.min AND COALESCE(bc.max, 999999);", nativeQuery = true)
	Optional<BMIClassification> findByBMI(Double bmiValue);

}
