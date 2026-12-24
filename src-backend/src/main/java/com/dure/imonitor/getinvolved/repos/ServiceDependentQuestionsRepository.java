package com.dure.imonitor.getinvolved.repos;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;

import net.sf.json.JSONArray;

/**
 * ServiceDependentQuestionsRepository to handle all GetInvolved API's call
 * interactions with database
 * 
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface ServiceDependentQuestionsRepository extends MongoRepository<ServiceDependentQuestions, Long> {

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(Long questionId, Long language);
	
	boolean existsByQuestionIdAndLanguageId(Long questionId, Long languageId);
	
	List<ServiceDependentQuestions> findByQuestionIdAndLanguageId(Long questionId, Long languageId);
	
	boolean existsByQuestionIdAndLanguageIdAndSelectedOptionAndIsActiveIsTrue(Long questionId, Long languageId, String selectedOption);

	List<ServiceDependentQuestions> findByQuestionId(Long id);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrue(
			Long serviceQuestionId, Long languageId, Long subQuestionId);

	List<ServiceDependentQuestions> findByQuestionIdAndDependentSubQuestionId(Long questionId, Long subQuestionId);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdOrderByIdAsc(Long serviceQuestionId, Long languageId);

	Long countByQuestionIdAndDependentSubQuestionId(Long serviceQuestionId, Long subQuestionId);

	List<ServiceDependentQuestions> findByQuestionIdAndSubQuestionId(Long questionId, Long subQuestionId);

	boolean existsByQuestionIdAndSubQuestionIdAndLanguageId(Long questionId, Long subQuestionId, Long languageId);

	ServiceDependentQuestions findByQuestionIdAndSubQuestionIdAndLanguageId(Long questionId, Long subQuestionId,
			Long languageId);

	boolean existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(Long questionId, Long subQuestionId,
			Long languageId);

	
	boolean existsByQuestionIdAndDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(Long questionId, Long subQuestionId,
			Long languageId);

	boolean existsByQuestionId(Long serviceQuestionId);

	ServiceDependentQuestions findByQuestionIdAndLanguageIdAndDependentSubQuestionId(Long questionId, Long languageId,
			Long dependentQuestionId);

	ServiceDependentQuestions findByQuestionIdAndLanguageIdAndSubQuestionId(Long questionId, Long languageId,
			Long subQuestionId);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(Long serviceQuestionId,
			Long languageId);

	ServiceDependentQuestions findByQuestionIdAndSubQuestionIdAndDependentSubQuestionId(Long quId, Long subQuestionId,Long dependentQuestionId);
	
	ServiceDependentQuestions findByQuestionIdAndIdAndIsActiveTrue(Long quId,Long id);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndSelectedOptionAndIsActiveIsTrue(
			Long serviceQuestionId, Long languageId, JSONArray selectedOption);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
			Long serviceQuestionId, Long languageId, Long subQuestionId);
	
	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdOrderBySequenceIdAsc(
			Long serviceQuestionId, Long languageId, Long subQuestionId);
	

	List<ServiceDependentQuestions> findByQuestionIdAndIsActiveIsTrue(Long questionId);

	void deleteByQuestionIdIn(List<Long> questionIds);

	List<ServiceDependentQuestions> findByQuestionIdIn(List<Long> questionIds);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrue(Long serviceQuestionId,
			Long languageId);

	ServiceDependentQuestions findByQuestionIdAndSubQuestionIdAndLanguageIdAndLanguageId(Long questionId,
			Long subQuestionId, Long languageId);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdDesc(Long serviceQuestionId,
			Long languageId);

	List<ServiceDependentQuestions> findByQuestionIdInAndLanguageIdAndIsActiveIsTrue(Set<Long> serviceQuesIds,
			Long languageId);

	ServiceDependentQuestions findBySubQuestionId(Long questionId);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndTypeInAndIsActiveTrue(Long questionId,
			Long languageId, List<String> questionTypeList);

	List<ServiceDependentQuestions> findByDependentSubQuestionIdAndLanguageIdAndTypeInAndIsActiveTrueOrderByIdAsc(
			Long subQuestionId, Long languageId, List<String> questionTypeList);

	ServiceDependentQuestions findByQuestionIdAndSelectedOptionAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(Long serviceQuestionId,
			String responseValue, Long languageId);

	ServiceDependentQuestions findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
			Long serviceQuestionId, String responseValue, Long languageId, long l);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveTrueOrderByIdAsc(Long serviceQuestionId, Long languageId);

	List<ServiceDependentQuestions> findByQuestionIdAndDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(
			Long serviceQuestionId, long l, Long languageId);

	List<ServiceDependentQuestions> findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(Long subQuestionId,
			Long languageId);

	List<ServiceDependentQuestions> findByQuestionIdAndIsActiveIsTrueOrderByIdAsc(Long serviceQuestionId);

	List<ServiceDependentQuestions> findByCommunityIdAndIdAndIsActiveTrue(String communityId, Long valueOf);

	ServiceDependentQuestions findByIdAndIsActiveTrue(Long valueOf);

	List<ServiceDependentQuestions> findByQuestionIdAndSubQuestionIdAndDependentSubQuestionIdAndIsActiveTrue(
			Long valueOf, Long subQuestionId, Long dependentSubQuestionId);

	List<ServiceDependentQuestions> findByQuestionIdAndSubQuestionIdAndIsActiveTrue(Long valueOf, Long subQuestionId);

	ServiceDependentQuestions findByIdAndLanguageIdAndIsActiveTrue(Long valueOf, Long languageId);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndSubQuestionIdAndDependentSubQuestionIdAndIsActiveTrue(
			Long valueOf, Long languageId, Long subQuestionId, Long dependentSubQuestionId);

	List<ServiceDependentQuestions> findByQuestionIdAndLanguageIdAndSubQuestionIdAndIsActiveTrue(Long valueOf,
			Long languageId, Long subQuestionId);

	ServiceDependentQuestions findByLanguageIdAndQuestionAndIsActiveAndCommunityId(Long languageId, String question, Boolean isActive, String communityId);

	List<ServiceDependentQuestions> findByQuestionIdAndDependentSubQuestionIdAndCommonIdentifierAndIsActiveIsTrue(
			Long serviceQuestionId, long l, String commonIdentifier);

	List<ServiceDependentQuestions> findByCommonIdentifierAndIsActiveIsTrue(String commonIdentifier);

	List<ServiceDependentQuestions> findByQuestionIdAndSubQuestionIdAndDependentSubQuestionIdAndLanguageId(
			Long serviceQuestionId, Long subQuestionId, Long serviceDependentSubQuestionId, int i);
	
	
	  List<ServiceDependentQuestions> findByQuestionIdAndDependentSubQuestionIdNot(
		        Integer questionId, Integer dependentSubQuestionId);
		    
		    List<ServiceDependentQuestions> findByQuestionIdAndSubQuestionId(
		        Integer questionId, Long subQuestionId);

			List<ServiceDependentQuestions> findByQuestionIdAndDependentSubQuestionId(int targetQuestionId,Integer dependentSubQuestionId);
}
