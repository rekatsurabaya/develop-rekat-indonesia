package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.CommunityCategoryQuestionResponse;

public interface CommunityCategoryQuestionResponseRepository extends MongoRepository<CommunityCategoryQuestionResponse,Long>{

	boolean existsByUserIdAndAdherenceJobId(Long adherenceJobId, Long userId);

	boolean existsByUserIdAndAdherenceJobIdAndQuestionIdAndLanguageId(Long adherenceJobId, Long userId, Long questionId,
			Long languageId);

	CommunityCategoryQuestionResponse findByUserIdAndAdherenceJobIdAndQuestionIdAndLanguageId(Long adherenceJobId,
			Long userId, Long questionId, Long languageId);

	List<CommunityCategoryQuestionResponse> findByUserIdAndAdherenceJobIdAndLanguageId(Long adherenceJobId, Long userId,
			Long languageId);

	List<CommunityCategoryQuestionResponse> findByUserIdAndAdherenceJobIdAndLanguageIdAndQuestionCategoryAndSubType(
			Long adherenceJobId, Long userId, long l, String category, String subType);

	List<CommunityCategoryQuestionResponse> findByUserIdAndAdherenceJobIdAndLanguageIdAndQuestionCategory(
			Long adherenceJobId, Long userId, long l, String category);

}
