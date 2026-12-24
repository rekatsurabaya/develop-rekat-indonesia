package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterTimeZone;

public interface MasterTimeZoneRepository extends MongoRepository<MasterTimeZone,Integer>{
	
	List<MasterTimeZone> findByIsactive(Boolean isactive);
	
	
}
