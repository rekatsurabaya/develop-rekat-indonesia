package com.dure.imonitor.cases.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.AnalyticCaseSetServiceDateWise;

@Repository
public interface AnalyticCaseSetServiceDateWiseRepository extends MongoRepository<AnalyticCaseSetServiceDateWise, Long>{

	List<AnalyticCaseSetServiceDateWise> findByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	//AnalyticCaseSetServiceDateWise findByCommunityIdAndLanguageIdAndCaseStatusIdAndCreatedDateBetween(String communityId, Long languageId, Integer caseStatusId, Date startDate, Date endDate);
	
	List<AnalyticCaseSetServiceDateWise> findByCommunityIdAndLanguageIdAndCreatedDateGreaterThanEqual(String communityId, Long languageId, Date from);

	List<AnalyticCaseSetServiceDateWise> findByCommunityIdAndCreatedDateGreaterThanEqual(String communityId,
			Date startDateForLastGivenDays);

	List<AnalyticCaseSetServiceDateWise> findByCommunityIdAndLanguageIdAndCaseStatusIdAndCreatedDateBetween(
			String communityId, Long languageId, Integer caseStatusId, Date from, Date from2);
	
	

}
