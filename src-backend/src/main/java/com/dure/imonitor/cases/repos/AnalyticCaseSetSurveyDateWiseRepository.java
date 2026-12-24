package com.dure.imonitor.cases.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.AnalyticCaseSetSurveyDateWise;

@Repository
public interface AnalyticCaseSetSurveyDateWiseRepository extends MongoRepository<AnalyticCaseSetSurveyDateWise, Long> {

	List<AnalyticCaseSetSurveyDateWise> findByCommunityIdAndLanguageIdAndSubmissionTypeIdAndCreatedDateBetween(
			String communityId, Long languageId, Long submissionTypeId, Date startDate, Date endDate);

	List<AnalyticCaseSetSurveyDateWise> findByCommunityIdAndLanguageIdAndCreatedDateGreaterThanEqual(String communityId,
			Long languageId, Date from);

}
