package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveyData;

@Repository
public interface ChartConfigSurveyDataRepository extends MongoRepository<ChartConfigSurveyData, Long> {

	ChartConfigSurveyData findByChartConfigSurveyId(Long chartConfigSurveyId);
	
}
