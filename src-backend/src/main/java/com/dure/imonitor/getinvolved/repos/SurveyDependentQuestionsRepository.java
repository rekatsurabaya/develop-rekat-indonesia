package com.dure.imonitor.getinvolved.repos;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;

/**
 * SurveyDependentQuestionsRepository to handle all getSurveySectionDependentQuestions API's call
 * interactions with database
 * 
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface SurveyDependentQuestionsRepository extends MongoRepository<SurveyDependentQuestions, Long> {

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(Long questionId, Long language);
	
	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(Long questionId, Long language);
	
	SurveyDependentQuestions findByQuestionIdAndLanguageIdAndId(Long questionId, Long languageId, Long id);
	
	boolean existsByQuestionIdAndLanguageId(Long questionId, Long languageId);
	
	List<SurveyDependentQuestions> findByQuestionIdAndLanguageId(Long questionId, Long languageId);

	boolean existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(Long id, Long languageId, Long subQuestionId);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionId(Long id, Long languageId,
			Long subQuestionId);
	
	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdOrderBySequenceIdAsc(Long id, Long languageId,
			Long subQuestionId);
	
	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(Long id, Long languageId,
			Long subQuestionId);
	
	boolean existsByQuestionId(Long surveySectionQuestionId);

	List<SurveyDependentQuestions> findByQuestionId(Long surveySectionQuestionId);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrue(
			Long surveySectionQuestionId, Long languageId, Long subQuestionId);

	boolean existsByQuestionIdAndSubQuestionIdAndLanguageId(Long surveySectionQuestionId, Long subQuestionId,
			Long languageId);

	SurveyDependentQuestions findByQuestionIdAndSubQuestionIdAndLanguageId(Long surveySectionQuestionId,
			Long subQuestionId, Long languageId);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdOrderByIdAsc(Long surveySectionQuestionId,
			Long languageId);

	List<SurveyDependentQuestions> findByQuestionIdAndDependentSubQuestionId(Long questionId, Long subQuestionId);

	List<SurveyDependentQuestions> findByQuestionIdAndSubQuestionId(Long questionId, Long subQuestionId);

	boolean existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(Long questionId, Long subQuestionId,
			Long languageId);

	SurveyDependentQuestions findByQuestionIdAndLanguageIdAndSubQuestionId(Long questionId, Long languageId,
			Long subQuestionId);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(Long surveySectionQuestionId,
			Long languageId);

	SurveyDependentQuestions findByIdAndLanguageId(Long id, Long languageId);

	SurveyDependentQuestions findByIdAndQuestionId(Long id, Long quId);
	
	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrue(Long quId, Long languageId);

	void deleteByQuestionIdIn(List<Long> questionIds);

	List<SurveyDependentQuestions> findByQuestionIdIn(List<Long> surveysIds);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderById(Long questionId,
			Long language);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdDesc(Long questionId,
			Long language);

	SurveyDependentQuestions findBySubQuestionId(Long subQuestionId);

	List<SurveyDependentQuestions> findByQuestionIdInAndLanguageIdAndIsActiveIsTrue(Set<Long> surveySecQuesIds, Long languageId);

	SurveyDependentQuestions findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
			Long surveySectionQuestionId, String responseValue, Long languageId, long l);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndTypeInAndIsActiveTrue(Long questionId,
			Long languageId, List<String> questionTypeList);

	List<SurveyDependentQuestions> findByDependentSubQuestionIdAndLanguageIdAndTypeInAndIsActiveTrueOrderByIdAsc(
			Long subQuestionId, Long languageId, List<String> questionTypeList);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrue(
			Long surveySectionQuestionId, CommunityLanguageLinking languageId);

	List<SurveyDependentQuestions> findByQuestionIdAndDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(
			Long surveySectionQuestionId, Long l, Long languageId);

	List<SurveyDependentQuestions> findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(Long subQuestionId,
			Long languageId);

	List<SurveyDependentQuestions> findByCommunityIdAndIdAndIsActiveTrue(String communityId, Long valueOf);

	List<SurveyDependentQuestions> findByQuestionIdAndLanguageIdAndSelectedOptionInAndDependentSubQuestionIdAndTypeInAndIsActiveTrue(
			Long surveySectionQuestionId, Long languageId, List<String> optionDetails, Long l,
			List<String> questionType);

	SurveyDependentQuestions findByIdAndIsActiveTrue(Long valueOf);

	List<SurveyDependentQuestions> findByQuestionIdAndSubQuestionIdAndDependentSubQuestionIdAndIsActiveTrue(Long valueOf, Long subQuestionId,
			Long dependentSubQuestionId);

	List<SurveyDependentQuestions> findByQuestionIdAndSubQuestionIdAndIsActiveTrue(Long valueOf, Long subQuestionId);

	SurveyDependentQuestions findByIdAndLanguageIdAndIsActiveTrue(Long valueOf, Long languageId);

	List<SurveyDependentQuestions> findByQuestionIdAndSubQuestionIdAndDependentSubQuestionIdAndLanguageIdAndIsActiveTrue(
			Long valueOf, Long subQuestionId, Long dependentSubQuestionId, Long languageId);

	List<SurveyDependentQuestions> findByQuestionIdAndSubQuestionIdAndLanguageIdAndIsActiveTrue(Long valueOf,
			Long subQuestionId, Long languageId);

	List<SurveyDependentQuestions> findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
			Long subQuestionId, Long languageId);

	SurveyDependentQuestions findByCommonIdentifierAndLanguageIdAndIsActiveIsTrue(String commonIdentifier,Long languageId);
	
	List<SurveyDependentQuestions> findByCommonIdentifierAndIsActiveIsTrue(String commonIdentifier);

}
