package com.dure.imonitor.cases.pojo;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.Data;

@Data
public class FormQuestionForFilter {
	private Integer questionId;
	private String questionName;
	private String name;
	private String questionType;
    private Map<Integer, String> optionMap;
    private Set<Object> response;
    private List<FormQuestionForFilter> dependentQuestionList;
    
	public FormQuestionForFilter(Integer questionId, String questionName, String name, String questionType,
			Map<Integer, String> optionMap, Set<Object> response) {
		this.questionId = questionId;
		this.questionName = questionName;
		this.name = name;
		this.questionType = questionType;
		this.optionMap = optionMap;
		this.response = response;
	}
	
	public FormQuestionForFilter() {
		
	}
    
    
}
