package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestionData;

@Repository
public interface ChartConfigSurveySectionQuestionDataRepository extends MongoRepository<ChartConfigSurveySectionQuestionData, Long> {

	ChartConfigSurveySectionQuestionData findByChartConfigQuestionId(Long chartConfigQuestionId);
}
