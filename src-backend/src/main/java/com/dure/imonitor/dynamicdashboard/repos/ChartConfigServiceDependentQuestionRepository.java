package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestion;

@Repository
public interface ChartConfigServiceDependentQuestionRepository extends MongoRepository<ChartConfigServiceDependentQuestion, Long> {

	List<ChartConfigServiceDependentQuestion> findByChartConfigId(Long chartConfigId);
	
	List<ChartConfigServiceDependentQuestion> findByServiceIdAndLanguageIdAndQuestionIdAndDependentQuestionIdAndOptionSelectedId(Long serviceId, Long languageId, Long questionId, Long dependentQuestionId, String optionSelectedId);
}
