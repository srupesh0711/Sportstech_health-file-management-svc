package com.sportstech.healthfile.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.library.ClientEnum;

@RepositoryRestResource(exported = false)
public interface ClientEnumRepository extends SportstechRepository<ClientEnum, Long> {

	@Query(value = "SELECT VALUE FROM client_enum;", nativeQuery = true)
	List<String> getAllClientNames();

}
