package com.sportstech.healthfile.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.healthfile.HealthFileData;

@RepositoryRestResource(exported = false)
public interface HealthFileDataRepository extends SportstechRepository<HealthFileData, Long> {

}
