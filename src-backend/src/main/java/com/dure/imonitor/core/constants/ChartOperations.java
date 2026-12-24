package com.dure.imonitor.core.constants;

public enum ChartOperations {

	COMMUNITY_COUNT("Community Count"),	
	
	SERVICE_COUNT("Service Count"),

	SURVEY_COUNT("Survey Count"),
	
	QUESTION_COUNT("Question Count"),
	
	CASESTATUS_COUNT("CaseStatus Count"),
	
	SUBMISSION_TYPE_COUNT("SubmissionType Count"),
	
	COMMUNITY_CASESTATUS_COUNT("Community CaseStatus Count"),
	
	COMMUNITY_SUBMISSION_TYPE_COUNT("Community SubmissionType Count"),
	
	DEPENDENT_QUESTION_COUNT("DependentQuestion Count"),
	
	TODAY_COUNT("Today Count");

	private String operationName;

	ChartOperations(String operationName) {

		this.operationName = operationName;
	}

	public String getOperationName() {

		return operationName;
	}
}