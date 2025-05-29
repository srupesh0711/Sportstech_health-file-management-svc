package com.sportstech.healthfile.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.user.User;

@RepositoryRestResource(exported = false)
public interface UserRepository extends SportstechRepository<User, Long> {

}
