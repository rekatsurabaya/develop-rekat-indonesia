
package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;

/**
 * SurveySectionQuestionsRepository to handle all getSurveySectionQuestions API's call interactions with database
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface SurveySectionQuestionsRepository extends MongoRepository<SurveySectionQuestions, Long> {

    List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long surveyId, Long sectionId, Long languageId);
    
    Long countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(String communityId, Long surveyId, Long sectionId, Long languageId);
    
    boolean existsByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageId(String communityId, Long surveyId, Long sectionId, Long surveySectionQuestionId, Long languageId);
    
    SurveySectionQuestions findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageId(String communityId, Long surveyId, Long sectionId, Long surveySectionQuestionId, Long languageId);

    List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionId(String communityId, Long surveyId, Long sectionId, Long surveySectionQuestionId);
    
    boolean existsBySectionIdAndLanguageId(Long sectionId, Long languageId);
    
    List<SurveySectionQuestions> findBySectionIdAndLanguageId(Long sectionId, Long languageId);
    
    boolean existsBySectionIdAndSurveySectionQuestionIdAndLanguageId(Long sectionId, Long surveySectionQuestionId, Long languageId);
    
    SurveySectionQuestions findBySectionIdAndSurveySectionQuestionIdAndLanguageId(Long sectionId, Long surveySectionQuestionId, Long languageId);

    boolean existsBySectionIdAndSurveySectionQuestionId(Long sectionId, Long surveySectionQuestionId);
    
    List<SurveySectionQuestions> findBySectionIdAndSurveySectionQuestionId(Long sectionId, Long surveySectionQuestionId);
    
    List<SurveySectionQuestions> findBySurveyIdAndSectionIdAndSurveySectionQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(Long surveyId, Long sectionId, Long surveySectionQuestionId);
    
    List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long surveyId, Long sectionId, Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(String string, Long surveyId,
			Long sectionId, Long languageId);

	boolean existsBySectionId(Long sectionId);

	List<SurveySectionQuestions> findBySectionId(Long sectionId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdInAndLanguageIdOrderBySequenceIdAsc(
			String communityId, Long surveyId, Long sectionId, List<Long> questions, Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(String string,
			Long surveyId, Long sectionId, Long valueOf);

	List<SurveySectionQuestions> findBysurveyIdOrderByIdAsc(Long surveyId);
	
	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveTrue(String communityId,
			Long surveyId, Long sectionId);
	 List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndIsActiveIsTrue(String communityId,Long surveyId, Long sectionId, Long surveySectionQuestionId);

	List<SurveySectionQuestions> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<SurveySectionQuestions> findBySurveyId(Long surveyId);

	void deleteBySurveyIdIn(List<Long> surveysIds);

	List<SurveySectionQuestions> findBySurveyIdIn(List<Long> surveysIds);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long languageId);
	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveTrue(String communityId,
			Long languageId, Long surveyId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrueOrderBySequenceIdAsc(
			String communityId, Long surveyId, Long sectionId, Long languageId);

	List<SurveySectionQuestions> findBySurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(Long surveyId,
			Long sectionId, Long languagaeId);

	List<SurveySectionQuestions> findBySurveyIdAndAndLanguageIdOrderBySequenceIdAsc(Long surveyId,
			long l);

	SurveySectionQuestions findByCommunityIdAndSurveySectionQuestionIdAndLanguageId(String communityId, Long valueOf,
			Long reqLanguageId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId,
			Long languageId);

	SurveySectionQuestions findBySurveySectionQuestionId(Long long1);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageIdAndIsActiveIsTrue(
			String communityId, Long surveyId, Long sectionId, Long surveySectionQuestionId, Long languageId);

	SurveySectionQuestions findBySurveySectionQuestionIdAndLanguageId(Long questionId, Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrueOrderBySurveyId(
			String communityId, Long surveyId, Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdDesc(String communityId,
			Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(String communityId,
			Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveIsTrue(String communityId,
			Long languageId, Long surveyId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveySectionQuestionIdAndIsActiveTrue(String communityId,
			Long surveySectionQuestionId);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndSurveyIdAndSectionIdAndIsActiveTrue(
			String communityId, Long languageId, Long surveyId, Long sectionId);
	
	SurveySectionQuestions findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageIdAndIsActiveTrue(
			String communityId, Long surveyId, Long sectionId, Long surveySectionQuestionId, Long languageId);


	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndSurveySectionQuestionIdAndIsActiveTrue(
			String communityId, Long languageId, Long valueOf);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(
			String communityId, Long surveyId, Long languageId);
	
	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(
			String communityId, Long surveyId, Long sectionId, Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			Long languageId);

	List<SurveySectionQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(String communityId,
			Long languageId);


	SurveySectionQuestions findByCommunityIdAndLanguageIdAndQuestionAndIsActiveTrue(String communityId,Long languageId,String question);

	SurveySectionQuestions findByCommunityIdAndLanguageIdAndQuestionAndSurveyIdAndSectionIdAndIsActiveTrue(
			String communityId, Long languageId, String questionName, Long surveyId, Long sectionId);

	List<SurveySectionQuestions> findByCommunityIdAndSurveyIdAndIsActiveIsTrue(String communityId, Long surveyId);
	List<SurveySectionQuestions> findByCommonIdentifierAndIsActiveIsTrue(String commonIdentifier);

	SurveySectionQuestions findByCommonIdentifierAndLanguageIdAndIsActiveIsTrue(String commonIdentifier,Long languageId);

}

