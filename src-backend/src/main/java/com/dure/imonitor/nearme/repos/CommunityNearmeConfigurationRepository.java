package com.dure.imonitor.nearme.repos;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.nearme.model.CommunityNearmeConfiguration;

@Repository
public interface CommunityNearmeConfigurationRepository extends MongoRepository<CommunityNearmeConfiguration, Long> {

	CommunityNearmeConfiguration findByCommunityId(String communityId);

	boolean existsByCommunityId(String communityId);
	
}
