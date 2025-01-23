package com.sportstech.healthfile.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.library.healthfile.HealthMetricsEnum;

@RepositoryRestResource(exported = false)
public interface HealthMetricsEnumRepository extends SportstechRepository<HealthMetricsEnum, Long> {

}
