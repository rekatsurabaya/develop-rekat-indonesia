package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestion;

@Repository
public interface ChartConfigServiceQuestionRepository extends MongoRepository<ChartConfigServiceQuestion, Long> {

	List<ChartConfigServiceQuestion> findByChartConfigId(Long chartConfigId);
	
	List<ChartConfigServiceQuestion> findByServiceIdAndLanguageIdAndQuestionIdAndOptionSelectedId(Long serviceId, Long languageId, Long questionId, String optionSelectedId);
}
