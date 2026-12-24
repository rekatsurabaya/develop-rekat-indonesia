package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionIdOptionMapServiceWise;
import com.dure.imonitor.cases.pojo.QuestionIdOptionMapSurveyWise;
import com.dure.imonitor.cases.pojo.QuestionIdOptionMapUserWise;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;

import lombok.Data;

@Data
public class GlobalFiltersRequest {
	private String communityId;
	private Long serviceId;
	private Long surveyId;
	private List<QuestionIdOptionMapServiceWise> questionIdOptionMapServiceWiseList;
	private List<QuestionIdOptionMapSurveyWise> questionIdOptionMapSurveyWiseList;
	private List<QuestionIdOptionMapUserWise> questionIdOptionMapUserWiseList;
	private FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations;
	private List<String> casesStatusList;
	private Boolean getUniqueCount = Boolean.FALSE;
}
