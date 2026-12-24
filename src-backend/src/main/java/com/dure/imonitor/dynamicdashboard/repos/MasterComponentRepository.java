package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.MasterComponent;

@Repository
public interface MasterComponentRepository extends MongoRepository<MasterComponent, Long> {

	List<MasterComponent> findAllByAndIsActiveIsTrue();
	
	MasterComponent findByName(String name);

}
