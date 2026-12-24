package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.mongodb.BasicDBObject;

@Repository
public interface CasesAggregatedDataRepository extends MongoRepository<CasesAggregatedData, Long> {

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);
	
	@Aggregation(pipeline=
		{
"{ $match: { 'communityId': ?0} }",
"{$unwind: { 'path' :'$userAggregatedData.userRegistrationQuestionList'}}",
"{$unwind:{ 'path' :'$userAggregatedData.userRegistrationQuestionList.response'}}",
"{ $match: { 'serviceId': ?1,'userAggregatedData.userRegistrationQuestionList.questionId':?2,'userAggregatedData.userRegistrationQuestionList.response':{$in:[?3]}} }",
"{ $group: {'_id': {'ServiceId': '$serviceId','QuestionId':'$userAggregatedData.userRegistrationQuestionList.questionId'},'count': {$sum: 1}}}",
"{$project:{_id:0,ServiceId:\"$_id.ServiceId\",questionId:\"$_id.QuestionId\",count:\"$count\"}}"
	})
	BasicDBObject serviceWisequestionWiseCount(String communityId,Long serviceId,Long questionId,List<String> res);

	

}
