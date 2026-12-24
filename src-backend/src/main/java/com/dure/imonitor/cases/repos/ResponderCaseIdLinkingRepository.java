package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.cases.model.ResponderCaseIdLinking;


public interface ResponderCaseIdLinkingRepository extends MongoRepository<ResponderCaseIdLinking, Long>{

	boolean existsByCommunityIdAndCaseId(String communityId, Long caseId);

	ResponderCaseIdLinking findByCommunityIdAndCaseId(String communityId, Long caseId);
	

}
