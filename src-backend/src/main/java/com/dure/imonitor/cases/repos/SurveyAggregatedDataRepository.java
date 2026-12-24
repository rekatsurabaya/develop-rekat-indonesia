package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.mongodb.BasicDBObject;

@Repository
public interface SurveyAggregatedDataRepository extends MongoRepository<SurveyAggregatedData, Long>{

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

	@Aggregation(pipeline=
		{
				"{ $match: { 'communityId': ?0,surveyId :?1,'isActive':true,surveyStatus:{$ne:'Draft'}}}",
				"{ $unwind: { 'path': '$surveyQuestionsList'} }",
				"{ $unwind: { 'path': '$surveyQuestionsList.response'}}",
				"{ $match: {'surveyQuestionsList.questionId':{$in:?2}}}",
				"{$group:{'_id':{'Option':'$surveyQuestionsList.response'},'Count':{'$sum':1},uniqueCounts:{$addToSet:'$userAggregatedData.userId'}}}",
				"{$group:{'_id':{},'Options':{'$push':'$_id.Option'},'counts':{'$push':'$Count'},UniqueCount:{$push:{$size:'$uniqueCounts'}}}}",
		})
	BasicDBObject questionOptionCount(String communityId,Long surveyid,List<Long> questionIds);
	
	@Aggregation(pipeline=
		{
				"{ $match: { 'communityId': ?0,surveyId :?1,'surveyCaseId':{$in:?2},'isActive':true,surveyStatus:{$ne:'Draft'}}}",
				"{ $unwind: { 'path': '$surveyQuestionsList'} }",
				"{ $unwind: { 'path': '$surveyQuestionsList.response'}}",
				"{ $match: {'surveyQuestionsList.questionId':{$in:?3}}}",
				"{$group:{'_id':{'Option':'$surveyQuestionsList.response'},'Count':{'$sum':1},uniqueCounts:{$addToSet:'$userAggregatedData.userId'}}}",
				"{$group:{'_id':{},'Options':{'$push':'$_id.Option'},'counts':{'$push':'$Count'},UniqueCount:{$push:{$size:'$uniqueCounts'}}}}",
		})
	BasicDBObject questionOptionCountwithRegistrationFilters(String communityId,Long surveyid,List<Long> caseIds,List<Long> questionIds);

	List<SurveyAggregatedData> findByCommunityIdAndSurveyIdAndIsActiveIsTrue(String communityId, Long surveyId);
	
	List<SurveyAggregatedData> findByUserId(List<Long> userIds);
}
