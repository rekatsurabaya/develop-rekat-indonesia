package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.RegistrationQuestions;

@Repository
public interface RegistrationQuestionsRepository  extends MongoRepository<RegistrationQuestions, Long> {

	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndQuestionId(String communityId, Long sequenceId);

	boolean existsByCommunityIdAndQuestionId(String communityId, Long questionId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			Long questionId);

	boolean existsByCommunityIdAndQuestionIdAndLanguageId(String communityId, Long id, Long languageId);

	RegistrationQuestions findByCommunityIdAndQuestionIdAndLanguageId(String communityId, Long id, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityId(String communityId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndQuestionIdInAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, List<Long> questions);

	List<RegistrationQuestions> findByCommunityIdAndQuestionIdAndIsActiveTrue(String communityId, Long questionId);

	List<RegistrationQuestions> findByCommunityIdAndIsActiveTrue(String communityId);

	List<RegistrationQuestions> findByQuestionIdIn(List<Long> questionIds);


	boolean existsByCommunityIdAndLanguageIdAndIsActiveTrue(String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsActiveTrue(String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<RegistrationQuestions> findByCommunityIdAndIsActiveIsTrueOrderByQuestionId(String communityId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndQuestionIdAndLanguageIdAndIsActiveIsTrue(String communityId,
			Integer questionId, Long languageId);


	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndQuestionCategoryOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndIsExtensionChatQuestionIsTrueAndLanguageIdOrderBySequenceIdAsc(
			String communityId, Long languageId);


	List<RegistrationQuestions> findByCommunityIdAndIsExtensionChatQuestionIsFalseAndLanguageIdOrderBySequenceIdAsc(
			String communityId, Long languageId);

	
	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsFalseAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsFalseAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsFalseAndQuestionCategoryOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsNullAndIsActiveIsTrueOrIsExtensionChatQuestionIsFalseAndIsActiveIsTrueOrderBySequenceIdAsc(
            String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsNullOrIsExtensionChatQuestionIsFalseOrderBySequenceIdAsc(
			String communityId, Long languageId);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsExtensionChatQuestionIsNullAndIsActiveIsTrueOrIsExtensionChatQuestionIsFalseAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<RegistrationQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsExtensionChatQuestionIsNullOrIsExtensionChatQuestionIsFalseOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	RegistrationQuestions findByCommunityIdAndQuestionAndLanguageId(String communityId, String question, Long languageId);

	RegistrationQuestions findByCommunityIdAndCommonIdentifierAndIsActiveAndLanguageId(String communityId, String commonIdentifier,
			Boolean isActive, Long languageId);

	RegistrationQuestions findByCommunityIdAndQuestionAndLanguageIdAndIsActiveTrue(String communityId, String question, Long languageId);
	
	List<RegistrationQuestions> findByCommunityIdAndCommonIdentifierAndAndIsActiveTrue(String communityId, String commonIdentifier);

}
