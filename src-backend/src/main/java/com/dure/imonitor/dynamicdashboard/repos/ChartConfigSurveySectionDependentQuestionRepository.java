package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestion;

@Repository
public interface ChartConfigSurveySectionDependentQuestionRepository
		extends MongoRepository<ChartConfigSurveySectionDependentQuestion, Long> {

	List<ChartConfigSurveySectionDependentQuestion> findByChartConfigId(Long chartConfigId);

	List<ChartConfigSurveySectionDependentQuestion> findBySurveyIdAndSectionIdAndLanguageIdAndQuestionIdAndDependentQuestionIdAndOptionSelectedId(
			Long surveyId, Long sectionId, Long languageId, Long questionId, Long dependentQuestionId,
			String optionSelectedId);
}
