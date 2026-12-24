package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurvey;

@Repository
public interface ChartConfigSurveyRepository extends MongoRepository<ChartConfigSurvey, Long> {

	List<ChartConfigSurvey> findByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);
	
	List<ChartConfigSurvey> findByChartConfigId(Long chartConfigId);
	
}
