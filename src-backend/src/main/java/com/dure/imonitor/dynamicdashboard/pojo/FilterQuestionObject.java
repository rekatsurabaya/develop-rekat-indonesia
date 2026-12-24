package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import lombok.Data;

@Data
public class FilterQuestionObject {

	private Long questionId;
	
	private List<FilterQuestionObject> childQuestions;
}
