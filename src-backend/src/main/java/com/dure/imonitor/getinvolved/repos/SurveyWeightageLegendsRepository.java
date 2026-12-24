package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.SurveyWeightageLegends;

@Repository
public interface SurveyWeightageLegendsRepository extends MongoRepository<SurveyWeightageLegends, Integer> {

	boolean existsByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(String communityId,Long surveyId, Long sectionId,Long languageId);

	

	
	

	SurveyWeightageLegends findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(String communityId, Long surveyId,Long languageId);

	boolean existsByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(String communityId, Long surveyId,Long languageId);

	List<SurveyWeightageLegends> findByCommunityIdAndLanguageIdAndIsActiveTrue(String communityId,Long languageId);

	SurveyWeightageLegends findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(String communityId, Long surveyId,
			Long sectionId,Long languageId);






	boolean existsByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(String communityId, Long surveyId,
			Long sectionId, Long languageId);






	List<SurveyWeightageLegends> findByCommunityIdAndSurveyIdAndIsActiveTrue(String communityId, Long surveyId);






	List<SurveyWeightageLegends> findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveTrue(String communityId,
			Long surveyId, Long sectionId);






	





	
	
	
	
	

	
	
	
}
