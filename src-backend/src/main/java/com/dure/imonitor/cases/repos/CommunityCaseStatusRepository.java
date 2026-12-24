package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.CommunityCaseStatus;

@Repository
public interface CommunityCaseStatusRepository extends MongoRepository<CommunityCaseStatus,Long>{
	
	CommunityCaseStatus findByCommunityId(String communityId);
	
}
