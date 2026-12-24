package com.dure.imonitor.cases.response;

import java.util.List;

import lombok.Data;

@Data
public class SurveyQuestionOptionCount {

	private List<Long> questionId;
	private List<String> optionMap;
	private List<Long> optionCount;
}
