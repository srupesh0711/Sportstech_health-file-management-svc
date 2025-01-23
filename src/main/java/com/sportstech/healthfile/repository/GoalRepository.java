package com.sportstech.healthfile.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.library.healthfile.GoalEnum;

@RepositoryRestResource(exported = false)
public interface GoalRepository extends SportstechRepository<GoalEnum, Long> {

}
