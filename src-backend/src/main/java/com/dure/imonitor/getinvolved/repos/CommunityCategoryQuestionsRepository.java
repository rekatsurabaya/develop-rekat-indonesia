package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.CommunityCategoryQuestions;


@Repository
public interface CommunityCategoryQuestionsRepository  extends MongoRepository<CommunityCategoryQuestions, Long> {
	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);

	List<CommunityCategoryQuestions> findByCommunityIdAndQuestionId(String communityId, Long sequenceId);

	boolean existsByCommunityIdAndQuestionId(String communityId, Long questionId);

	List<CommunityCategoryQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			Long languageId);

	List<CommunityCategoryQuestions> findByCommunityIdAndQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			Long questionId);

	boolean existsByCommunityIdAndQuestionIdAndLanguageId(String communityId, Long id, Long languageId);

	CommunityCategoryQuestions findByCommunityIdAndQuestionIdAndLanguageId(String communityId, Long id, Long languageId);

	List<CommunityCategoryQuestions> findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long languageId);

	List<CommunityCategoryQuestions> findByCommunityId(String communityId);

	List<CommunityCategoryQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, long l, String questionCategory);

	List<CommunityCategoryQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryAndSubTypeAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory, String subType);

	List<CommunityCategoryQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryAndSubTypeOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory, String subType);

	List<CommunityCategoryQuestions> findByCommunityIdAndLanguageIdAndQuestionCategoryOrderBySequenceIdAsc(
			String communityId, Long languageId, String questionCategory);

	List<CommunityCategoryQuestions> findByCommunityIdAndQuestionCategoryAndSubTypeAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, String questionCategory, String subType);

	List<CommunityCategoryQuestions> findByCommunityIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, String questionCategory);

	List<CommunityCategoryQuestions> findByCommunityIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId);

	List<CommunityCategoryQuestions> findByCommunityIdAndQuestionCategoryAndSubTypeOrderBySequenceIdAsc(
			String communityId, String questionCategory, String subType);

	List<CommunityCategoryQuestions> findByCommunityIdAndQuestionCategoryOrderBySequenceIdAsc(String communityId,
			String questionCategory);

	List<CommunityCategoryQuestions> findByCommunityIdOrderBySequenceIdAsc(String communityId);
}
