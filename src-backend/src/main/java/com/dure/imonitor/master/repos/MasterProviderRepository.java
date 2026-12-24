package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterProvider;

public interface MasterProviderRepository extends MongoRepository<MasterProvider,Integer> {
	
	List<MasterProvider> findByIsactive(Boolean isactive);

	
}
