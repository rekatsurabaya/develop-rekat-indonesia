package com.dure.imonitor.cases.pojo;

import lombok.Data;

@Data
public class DependentQuestionData {
	
    private Long caseId;
	
	private String parentQuestion;
	
	private String dependentQuestion;
	
	private String dependentResponse;

}
