package com.dure.imonitor.cases.pojo;

import java.util.LinkedList;

import lombok.Data;

@Data
public class SurveyQuestionOptionResponseData {
	private Long surveyId;
	private String surveyName;
	private Long sectionId;
	private Long submissionTypeId;
	private LinkedList<QuestionResponse> questionResponseList;
}
