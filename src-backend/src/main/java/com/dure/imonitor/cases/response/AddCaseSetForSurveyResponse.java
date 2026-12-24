package com.dure.imonitor.cases.response;

import lombok.Data;

@Data
public class AddCaseSetForSurveyResponse {

	private Boolean scoreFlag=Boolean.FALSE;
	
	private String messasge;
	
	private  Integer score;
	
	private Long caseRefId;
}
