package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.AnalyticCaseSetService;
import com.dure.imonitor.cases.pojo.CaseSetServiceCaseStatus;
import com.dure.imonitor.cases.pojo.CaseSetStatsForService;


@Repository
public interface AnalyticCaseSetServiceRepository extends MongoRepository<AnalyticCaseSetService, Long>{

	List<AnalyticCaseSetService> findByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	AnalyticCaseSetService findByCommunityIdAndLanguageIdAndServiceIdAndCaseStatusId(String communityId,
			Long languageId, Long serviceId, Integer caseStatusId);
	
	boolean existsByCommunityIdAndLanguageIdAndServiceId(String communityId, Long languageId, Long serviceId);
	
	AnalyticCaseSetService findByCommunityIdAndLanguageIdAndServiceIdAndTotalCountGreaterThan(String communityId,
			Long languageId, Long serviceId, Long value);
	/*
	@Aggregation(pipeline = { "{$match: {$and : [{communityId: ?0}, {languageId: ?1}]}}",
			"{'$group': {'_id': {'serviceId': '$serviceId','serviceName': '$serviceName'},'caseStatusDetails': { '$push': { 'caseStatus': '$caseStatus', 'caseStatusId': '$caseStatusId','count': '$count'}}}}",
			"{'$project': {'_id': 0,'serviceId': '$_id.serviceId','serviceName': '$_id.serviceName','caseStatusDetails': 1 }}" })
	List<CaseSetStatsForService> getCaseSetStatsForService(String communityId, Long languageId);*/
	

	@Aggregation(pipeline = { "{$match: {$and : [{communityId: ?0}, {isActive: true}]}}",
			"{'$group': {'_id': {'serviceId': '$serviceId','serviceName': '$serviceName'},'caseStatusDetails': { '$push': { 'caseStatus': '$caseStatus', 'caseStatusId': '$caseStatusId','count': '$count'}}}}",
			"{'$project': {'_id': 0,'serviceId': '$_id.serviceId','serviceName': '$_id.serviceName','caseStatusDetails': 1 }}" })
	List<CaseSetStatsForService> getCaseSetStatsForService(String communityId);
	
/*	@Aggregation(pipeline = { "{$match: {$and : [{communityId: ?0}, {languageId: ?1}]}}",
			"{'$group': {'_id': {'caseStatusId': '$caseStatusId','caseStatus': '$caseStatus'},'count': {'$sum': '$count'}}}",
			"{'$project': {'_id': 0,'caseStatusId': '$_id.caseStatusId','caseStatus': '$_id.caseStatus', 'count': 1}}" })
	List<CaseSetServiceCaseStatus> getCaseStatusTotalCounts(String communityId, Long languageId);*/

	@Aggregation(pipeline = { "{$match: {$and : [{communityId: ?0}]}}",
			"{'$group': {'_id': {'caseStatusId': '$caseStatusId','caseStatus': '$caseStatus'},'count': {'$sum': '$count'}}}",
			"{'$project': {'_id': 0,'caseStatusId': '$_id.caseStatusId','caseStatus': '$_id.caseStatus', 'count': 1}}" })
	List<CaseSetServiceCaseStatus> getCaseStatusTotalCounts(String communityId);
	
	boolean existsByCommunityIdAndServiceId(String communityId, Long serviceId);
	
	List<AnalyticCaseSetService> findByCommunityIdAndServiceId(String communityId, Long serviceId);

	List<AnalyticCaseSetService> findByCommunityIdAndServiceIdAndTotalCountGreaterThan(String communityId,
			Long serviceId, long l);


	
}
