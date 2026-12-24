package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.SurveySection;

/**
 * SurveySectionRepository to handle all SurveySection API's call interactions
 * with database
 * 
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface SurveySectionRepository extends MongoRepository<SurveySection, Long> {

	Long countByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);
	
	boolean existsByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(String communityId, Long surveyId, Long sectionId, Long languageId);
	
	SurveySection findByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(String communityId, Long surveyId, Long sectionId, Long languageId);

	List<SurveySection> findByCommunityIdAndSurveyIdAndSectionId(String communityId, Long surveyId, Long sectionId);
	
	boolean existsBySurveyIdAndLanguageId(Long surveyId, Long languageId);
	
	List<SurveySection> findBySurveyIdAndLanguageId(Long surveyId, Long languageId);
	
    boolean existsBySurveyId(Long surveyId);
	
	List<SurveySection> findBySurveyId(Long surveyId);
	
    boolean existsBySurveyIdAndSectionIdAndLanguageId(Long surveyId, Long sectionId, Long languageId);
	
	SurveySection findBySurveyIdAndSectionIdAndLanguageId(Long surveyId, Long sectionId, Long languageId);
	
	boolean existsBySurveyIdAndSectionId(Long surveyId, Long sectionId);
		
	List<SurveySection> findBySurveyIdAndSectionId(Long surveyId, Long sectionId);
	
	List<SurveySection> findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long surveyId, Long languageId);
	
	List<SurveySection> findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long surveyId, Long sectionId);
	
	List<SurveySection> findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long surveyId, Long languageId);

	List<SurveySection> findByCommunityIdAndName(String communityId, String name);

	SurveySection findByCommunityIdAndSurveyIdAndName(String communityId,Long surveyId, String name);

	SurveySection findByCommunityIdAndSurveyIdAndNameAndIsActiveTrue(String communityId, Long surveyId, String sectionName);

	void deleteBySurveyIdIn(List<Long> surveysIds);

	List<SurveySection> findBySurveyIdIn(List<Long> surveysIds);
	
	List<SurveySection> findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveTrue(String communityId,
			Long languageId, Long surveyId);

	List<SurveySection> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long languageId);

	List<SurveySection> findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long surveyId,
			Long languageId);

	List<SurveySection> findByCommunityIdAndSurveyIdAndSectionIdInAndLanguageIdOrderBySequenceIdAsc(String communityId,
			Long surveyId, List<Long> sectionIds, Long languageId);

	List<SurveySection> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(String communityId,
			Long languageId);

}