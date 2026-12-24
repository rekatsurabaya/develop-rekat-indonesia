package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.AnalyticCaseSetSurvey;
import com.dure.imonitor.cases.pojo.CaseSetStatsForSurvey;
import com.dure.imonitor.cases.pojo.CaseSetSurveySubmission;

@Repository
public interface AnalyticCaseSetSurveyRepository extends MongoRepository<AnalyticCaseSetSurvey, Long> {

	List<AnalyticCaseSetSurvey> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	AnalyticCaseSetSurvey findByCommunityIdAndLanguageIdAndSurveyIdAndSubmissionTypeId(String communityId,
			Long languageId, Long surveyId, Long submissionTypeId);

	@Aggregation(pipeline = { "{$match: {$and : [{communityId: ?0}, {languageId: ?1}]}}",
			"{'$group': {'_id': {'submissionTypeId': '$submissionTypeId','submissionType': '$submissionType'},'totalCount': {'$sum': '$totalCount'}}}",
			"{'$project': {'_id': 0,'submissionTypeId': '$_id.submissionTypeId','submissionType': '$_id.submissionType', 'totalCount': 1}}" })
	List<CaseSetSurveySubmission> getSubmissionTypeTotalCounts(String communityId, Long languageId);

	@Aggregation(pipeline = { "{$match: {$and : [{communityId: ?0}, {languageId: ?1}]}}",
			"{'$group': {'_id': {'surveyId': '$surveyId','surveyName': '$surveyName'},'submissions': { '$push': { 'submissionType': '$submissionType', 'submissionTypeId': '$submissionTypeId','totalCount': '$totalCount'}}}}",
			"{'$project': {'_id': 0,'surveyId': '$_id.surveyId','surveyName': '$_id.surveyName','submissions': 1 }}" })
	List<CaseSetStatsForSurvey> getCaseSetStatsForSurvey(String communityId, Long languageId);

}
