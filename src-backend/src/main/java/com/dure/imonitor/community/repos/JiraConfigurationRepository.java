package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.JiraConfiguration;

@Repository
public interface JiraConfigurationRepository extends MongoRepository<JiraConfiguration,Long>{
	
	JiraConfiguration findByCommunityId(String communityId);
	
	Boolean existsByCommunityId(String communityId);
	

}
