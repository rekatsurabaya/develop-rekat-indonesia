package com.dure.imonitor.cases.response;

import java.util.List;

import lombok.Data;

@Data
public class QuestionResponseData {

	private String question;
	private List<String> response;
	private List<DependentQuestionResponseData> dependentQuestionResponseData;
	
}
