package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestionData;

@Repository
public interface ChartConfigSurveySectionDependentQuestionDataRepository
		extends MongoRepository<ChartConfigSurveySectionDependentQuestionData, Long> {

	ChartConfigSurveySectionDependentQuestionData findByChartConfigDependentQuestionId(
			Long chartConfigDependentQuestionId);
}
