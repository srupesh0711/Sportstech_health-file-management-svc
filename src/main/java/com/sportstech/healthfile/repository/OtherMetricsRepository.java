package com.sportstech.healthfile.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.library.healthfile.OtherMetricsEnum;

@RepositoryRestResource(exported = false)
public interface OtherMetricsRepository extends SportstechRepository<OtherMetricsEnum, Long> {

	@Query(value = "select * from other_metrics_enum where value='WEIGHT'", nativeQuery = true)
	OtherMetricsEnum getByValueWeight();

	@Query(value = "select * from other_metrics_enum where value='BMI'", nativeQuery = true)
	OtherMetricsEnum getByValueBMI();

}
