package com.dure.imonitor.getinvolved.repos;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;

/**
 * MasterSurveyRepository to handle all MasterSurvey API's call interactions
 * with database
 * 
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface MasterSurveyRepository extends MongoRepository<MasterSurvey, Long> {

	List<MasterSurvey> findByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	List<MasterSurvey> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long languageId);

	boolean existsBySurveyIdAndLanguageId(Long surveyId, Long languageId);

	MasterSurvey findBySurveyIdAndLanguageId(Long surveyId, Long languageId);
	
	List<MasterSurvey> findByCommunityId(String communityId);
	
	List<MasterSurvey> findByCommunityIdAndCreatedDateBetween(String communityId,Date from,Date to);
	
	List<MasterSurvey> findByCommunityIdAndChannelType(String communityId,String channelType);

	List<MasterSurvey> findByCommunityIdAndLanguageIdAndChannelType(String communityId, Long languageId, String channelType);

	List<MasterSurvey> findByCommunityIdAndLanguageIdAndCreatedDateBetween(String communityId, Long languageId, Date from,
			Date to);
	
	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	boolean existsByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);
	
	MasterSurvey findByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);

	List<MasterSurvey> findByCommunityIdAndSurveyId(String communityId, Long surveyId);
	
	boolean existsByCommunityIdAndSurveyId(String communityId, Long surveyId);
	
	List<MasterSurvey> findByCommunityIdAndSurveyIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long surveyId);

	MasterSurvey findByCommunityIdAndNameAndLanguageId(String string, String surveyName, Long languageId);

	Long countByCommunityId(String communityId);

	List<MasterSurvey> findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long languageId);

	MasterSurvey findByCommunityIdAndNameAndLanguageIdAndIsActiveTrue(String communityId, String surveyName, Long languageId);

	List<MasterSurvey> findByCommunityIdAndSurveyIdNotInAndIsActiveTrueOrderByCreatedDateDesc(String communityId, List<Long> surveyIds);
	
	List<MasterSurvey> findByCommunityIdAndIsActive(String communityId);

	Optional<MasterSurvey> findBySurveyIdAndLanguageIdAndIsActiveTrue(Long surveyId, Long languageId);

	void deleteBySurveyIdIn(List<Long> surveysIds);

	List<MasterSurvey> findBySurveyIdIn(List<Long> surveysIds);

	List<MasterSurvey> findByCommunityIdAndIsActiveTrue(String communityId);

	List<MasterSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrue(String communityId, Long languageId);

	List<MasterSurvey> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(String communityId,
			Long languageId);

	List<MasterSurvey> findByCommunityIdAndIsActiveTrueAndSurveyScoreFlag(String communityId, Boolean true1);

	List<MasterSurvey> findByCommunityIdAndSurveyScoreFlagIsTrue(String communityId);

	MasterSurvey findBySurveyId(Long long1);

	MasterSurvey findBySurveyIdAndCommunityId(Long surveyId,String communityId);

	List<MasterSurvey> findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveIsTrue(String communityId, Long languageId,
			Long surveyId);

	List<MasterSurvey> findByCommunityIdAndNameAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			String string, Long languageId);

	List<MasterSurvey> findByCommunityIdAndCategoryNameAndLanguageIdOrderBySequenceIdAsc(String communityId,
			String categoryName, Long languageId);

	MasterSurvey findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long languageId,
																				  Long surveyId);

	List<MasterSurvey> findByCommunityIdAndIsActiveTrueAndMasterCategory(String communityId, Long masterCategoryId);

	//List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceFalseAndIsActiveTrue(String communityId,Long languageId);

	List<MasterSurvey> findByCommunityIdAndIsActiveTrueAndCategoryName(String communityId, String categoryName);

	List<MasterSurvey> findBySurveyIdAndLanguageIdAndCommunityIdAndIsActiveTrue(Long surveyId, Long languageId,
			String communityId);


}
