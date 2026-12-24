package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityConfiguration;

@Repository
public interface CommunityConfigurationRepository extends MongoRepository<CommunityConfiguration,Long> {
	
	CommunityConfiguration findByCommunityId(String communityId);

}
