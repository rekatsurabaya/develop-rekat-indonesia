package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterPages;

@Repository
public interface MasterPagesRepository extends MongoRepository<MasterPages,Integer> {
	
	
	public MasterPages findByPagenameAndIsactive(String pagename, Boolean isactive);
	
	
}
