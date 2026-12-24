package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterConfigurationTime;

public interface MasterConfigurationTimeRepository extends MongoRepository <MasterConfigurationTime,Long> {

	

}