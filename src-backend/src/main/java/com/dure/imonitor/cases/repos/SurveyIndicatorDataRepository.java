package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.SurveyIndicatorData;

@Repository
public interface SurveyIndicatorDataRepository extends MongoRepository<SurveyIndicatorData, Long> {

	List<SurveyIndicatorData> findByCommunityIdAndSurveyId(String communityId, Long surveyId);

	boolean existsByCommunityIdAndLanguageId(String communityId, Long languageId);

	void deleteByCommunityIdAndLanguageId(String communityId, Long languageId);

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

	List<SurveyIndicatorData> findByCommunityIdAndLanguageIdAndSurveyIdIn(String communityId, Long languageId,
			List<Long> surveyIds);

	List<SurveyIndicatorData> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	SurveyIndicatorData findByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);

	boolean existsByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);

	boolean existsByCommunityIdAndSurveyId(String communityId, Long surveyId);

}
