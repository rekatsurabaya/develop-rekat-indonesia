package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;

public interface MasterFacilitySurveyLinkingRepository extends MongoRepository<MasterFacilitySurveyLinking, Integer>{

	boolean existsByCommunityIdAndCohortNameAndIsActiveTrue(String communityId, String cohortName);

	List<MasterFacilitySurveyLinking> findByCommunityId(String communityId);

	MasterFacilitySurveyLinking findByCommunityIdAndCohortName(String communityId, String cohortName);

	MasterFacilitySurveyLinking findBySurveyIdInAndCommunityId(List<Long> surveyId,
			String communityId);

	boolean existsByCommunityIdAndSurveyIdIn(String communityId, List<Long> surveyId);

	

}
