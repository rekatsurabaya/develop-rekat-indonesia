package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;

@Repository
public interface RegistrationDependentQuestionsRepository extends  MongoRepository<RegistrationDependentQuestions, Long> {

	Long countByLanguageIdAndQuestionId(Long languageId, Long questionId);

	Long countByLanguageIdAndQuestionIdAndDependentSubQuestionId(Long languageId,
			Long questionId, Long subQuestionId);


	List<RegistrationDependentQuestions> findByQuestionIdAndSubQuestionId(Long questionId, Long questionId2);

	boolean existsBySubQuestionId(Long subQuestionId);

	List<RegistrationDependentQuestions> findBySubQuestionId(Long subQuestionId);

	List<RegistrationDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
			Long questionId, Long languageId);

	boolean existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(Long questionId, Long languageId,
			Long subQuestionId);

	List<RegistrationDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
			Long questionId, Long languageId, Long subQuestionId);

	boolean existsByQuestionIdAndLanguageIdAndId(Long questionId, Long languageId, Long subQuestionId);

	RegistrationDependentQuestions findByQuestionIdAndLanguageIdAndId(Long id, Long languageId, Long id2);

	Long countByLanguageIdAndQuestionIdAndSubQuestionId(Long languageId, Long questionId, long subQuestionId);

	boolean existsByQuestionIdAndSubQuestionIdAndLanguageId(Long questonId, Long subQuestionId, Long languageId);

	RegistrationDependentQuestions findByQuestionIdAndSubQuestionIdAndLanguageId(Long questonId, Long subQuestionId,
			Long languageId);

	List<RegistrationDependentQuestions> findByQuestionId(Long questionId);

	List<RegistrationDependentQuestions> findByDependentSubQuestionId(Long subQuestionId);

	List<RegistrationDependentQuestions> findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(Long questionId,
			Long languageId);

	List<RegistrationDependentQuestions> findByQuestionIdAndLanguageIdAndDependentSubQuestionIdOrderBySequenceIdAsc(
			Long questionId, Long languageId, Long subQuestionId);

	List<RegistrationDependentQuestions> findByQuestionIdAndDependentSubQuestionId(Long questionId, Long subQuestionId);

	boolean existsByQuestionIdAndLanguageId(Long questionId, Long languageId);

	boolean existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(Long questionId, Long subQuestionId,
			Long languageId);

	List<RegistrationDependentQuestions> findByQuestionIdIn(List<Long> questionIds);

	List<RegistrationDependentQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId,
			Integer languageId);

	List<RegistrationDependentQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId,
			Long languageId);

	List<RegistrationDependentQuestions> findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(Long questionId,
			Long languageId);

	RegistrationDependentQuestions findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdIsNullAndIsActiveIsTrueOrderByIdAsc(
			Integer questionId, Integer response, Long languageId);

	
	
	/*List<RegistrationDependentQuestions> findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
			Integer questionId, Integer response, Long languageId, Long l);*/

	RegistrationDependentQuestions findByCommunityIdAndQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
			String communityId, Integer questionId, Integer responseValue, Long languageId, Long dependentSubQuestionId);

	List<RegistrationDependentQuestions> findByQuestionIdAndSelectedOptionAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(
			Long valueOf, String response, Long languageId);

	List<RegistrationDependentQuestions> findByQuestionIdAndDependentSubQuestionIdAndSelectedOptionAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(
			Long valueOf, Long dependentSubQuestionId, Integer response, Long languageId);
	
	RegistrationDependentQuestions findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
			Integer questionId, Integer response, Long languageId, Long l);

	List<RegistrationDependentQuestions> findByCommunityIdAndSubQuestionIdAndIsActiveTrue(String communityId,
			Long valueOf);

	List<RegistrationDependentQuestions> findByQuestionIdAndCommunityIdAndLanguageIdOrderBySequenceIdAsc(
			Long questionId, String communityId, Long languageId);

	List<RegistrationDependentQuestions> findByQuestionIdAndCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
			Long questionId, String communityId, Long languageId);

	RegistrationDependentQuestions findByQuestionIdAndQuestionAndLanguageId(Long stateQuestionId, String string,
			long l);

	RegistrationDependentQuestions findByQuestionIdAndSubQuestionIdAndLanguageIdAndCommunityId(Long questionId,
			Long subQuestionId, Long languageId, String communityId);

	

	List<RegistrationDependentQuestions> findByQuestionIdAndSubQuestionIdAndCommunityId(Long questionId,
			Long subQuestionId, String communityId);

	RegistrationDependentQuestions findByCommonIdentifierAndLanguageIdAndIsActiveIsTrue(String commonIdentifier,Long languageId);


	List<RegistrationDependentQuestions> findByCommunityIdAndCommonIdentifierAndAndIsActiveTrue(String communityId, String commonIdentifier);


}
