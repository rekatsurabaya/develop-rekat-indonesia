package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestionData;

@Repository
public interface ChartConfigServiceQuestionDataRepository extends MongoRepository<ChartConfigServiceQuestionData, Long> {

	ChartConfigServiceQuestionData findByChartConfigQuestionId(Long chartConfigQuestionId);
}
