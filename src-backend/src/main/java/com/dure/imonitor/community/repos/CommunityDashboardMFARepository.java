package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityDashboardMFA;

@Repository
public interface CommunityDashboardMFARepository extends MongoRepository<CommunityDashboardMFA,Long> {
	
	CommunityDashboardMFA findByCommunityId(String communityId);

}
