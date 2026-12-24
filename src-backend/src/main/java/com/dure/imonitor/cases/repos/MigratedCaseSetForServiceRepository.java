package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.cases.model.MigratedCaseSetServiceDetails;

public interface MigratedCaseSetForServiceRepository extends MongoRepository<MigratedCaseSetServiceDetails, Long>{

}

 
