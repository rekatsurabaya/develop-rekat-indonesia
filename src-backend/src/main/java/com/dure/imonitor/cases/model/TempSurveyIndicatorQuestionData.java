package com.dure.imonitor.cases.model;

import java.util.LinkedHashMap;

import lombok.Data;

@Data
public class TempSurveyIndicatorQuestionData {
	private Long questionId;
	private Long languageId;
	private String questionName;
	private Long subQuestionId;
	private LinkedHashMap<String,Integer> optionMap;
	private Boolean isActive = Boolean.TRUE;
}
