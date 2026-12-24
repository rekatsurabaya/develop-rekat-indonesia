package com.dure.imonitor.cases.response;

import java.util.List;

import lombok.Data;

@Data
public class DependentQuestionResponseData {

	private String dependentQuestion;
	private List<String> dependentResponse;
}
