package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionIdOptionMapSurveyWise;

import lombok.Data;

@Data
public class GetSurveyIndicatorDataWithGlobalFiltersRequest {
	private String communityId;
	private Long surveyId;
	private List<QuestionIdOptionMapSurveyWise> questionIdOptionMapSurveyWiseList;
}
