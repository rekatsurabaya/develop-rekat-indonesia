package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestion;

@Repository
public interface ChartConfigSurveySectionQuestionRepository extends MongoRepository<ChartConfigSurveySectionQuestion, Long> {

	List<ChartConfigSurveySectionQuestion> findByChartConfigId(Long chartConfigId);
	
	List<ChartConfigSurveySectionQuestion> findBySurveyIdAndSectionIdAndLanguageIdAndQuestionIdAndOptionSelectedId(Long surveyId, Long sectionId, Long languageId, Long questionId, String optionSelectedId);
}
