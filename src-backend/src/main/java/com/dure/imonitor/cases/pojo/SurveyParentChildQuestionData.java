package com.dure.imonitor.cases.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class SurveyParentChildQuestionData {
	private Long id;
	private Long surveyId;
	private Long questionId;
	private String questionName;
	private String sectionName;
	private Long sectionId;
	private Map<String,String> optionMap;
	private String questionType;
	private Long parentQuestionId;
	private Long subQuestionId;
	private String identifier;
	private String questionIdentifier;
	private String commonIdentifier;
}
