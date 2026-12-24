package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestionData;

@Repository
public interface ChartConfigServiceDependentQuestionDataRepository extends MongoRepository<ChartConfigServiceDependentQuestionData, Long> {

	ChartConfigServiceDependentQuestionData findByChartConfigDependentQuestionId(Long chartConfigDependentQuestionId);
}
