package com.dure.imonitor.cases.response;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import lombok.Data;

@Data
public class QuestionResponseCount {

	private Long questionId;

	private String questionName;
	private Long languageId;
	private Map<String, Integer> optionMap = new HashMap<String, Integer>();
	Set<QuestionResponseCount> dependentQuestionResponse = new HashSet<QuestionResponseCount>();

}
