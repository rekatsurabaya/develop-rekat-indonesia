package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionIdOptionMapSurveyWise;

import lombok.Data;

@Data
public class GetSurveyIndicatorDataWithGlobalFiltersResponse {
	private String communityId;
	private Long surveyId;
	private List<QuestionIdOptionMapSurveyWise> questionIdOptionMapSurveyWiseList;
}
