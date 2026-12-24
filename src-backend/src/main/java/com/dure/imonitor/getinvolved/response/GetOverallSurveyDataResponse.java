package com.dure.imonitor.getinvolved.response;

import lombok.Data;

@Data
public class GetOverallSurveyDataResponse {
	
	private Long surveyId;
	private String surveyName;
	private Long formsCount;
	private Long uniqueCount;

}
