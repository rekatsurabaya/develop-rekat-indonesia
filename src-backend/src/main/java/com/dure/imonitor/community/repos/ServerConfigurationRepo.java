package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.ServerConfiguration;


public interface ServerConfigurationRepo extends MongoRepository <ServerConfiguration,Long>{
	
	boolean existsById(String communityId);

	List<ServerConfiguration> findById(String communityId);

}
