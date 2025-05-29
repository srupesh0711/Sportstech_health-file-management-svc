package com.sportstech.healthfile.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.user.persona.UserMeasurementHistory;

@RepositoryRestResource(exported = false)
public interface UserMeasurementHistoryRepository extends SportstechRepository<UserMeasurementHistory, Long> {

}
