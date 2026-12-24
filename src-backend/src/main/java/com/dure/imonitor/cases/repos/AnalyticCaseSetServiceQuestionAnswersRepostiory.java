package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.AnalyticCaseSetServiceQuestionAnswers;

@Repository
public interface AnalyticCaseSetServiceQuestionAnswersRepostiory extends MongoRepository<AnalyticCaseSetServiceQuestionAnswers, Long>{

	AnalyticCaseSetServiceQuestionAnswers findByUserIdAndCommunityIdAndCaseId(Long userId, String communityId, long id);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	AnalyticCaseSetServiceQuestionAnswers findByCaseId(long id);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityId(String communityId);
	
	boolean existsByCommunityIdAndServiceId(String communityId, Long languageId);
	
	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndServiceId(String communityId, Long languageId);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndUserId(String communityId, Long userId);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId,
			Long languageId);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndCaseStatusAndLanguageIdAndIsActiveIsTrue(
			String communityId, String caseStatus, Long languageId);

	List<AnalyticCaseSetServiceQuestionAnswers> findByCommunityIdAndCaseStatusAndIsActiveIsTrue(String communityId,
			String caseStatus);

	

}
