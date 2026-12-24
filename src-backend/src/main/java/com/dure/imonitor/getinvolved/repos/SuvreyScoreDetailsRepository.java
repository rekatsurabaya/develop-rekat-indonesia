package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.SurveyScoreDetails;

@Repository
public interface SuvreyScoreDetailsRepository extends MongoRepository<SurveyScoreDetails, Integer>{

	
	SurveyScoreDetails findByCommunityIdAndUserIdAndCaseSetSurveyId(String communityId,Long userId,Long caseSetSurveyId);

	List<SurveyScoreDetails> findByCommunityIdAndUserId(String communityId, Long userId);

	List<SurveyScoreDetails> findByCommunityId(String communityId);
	
	
}
