package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.getinvolved.pojo.DependentQuestions;

import lombok.Data;

@Data
public class QuestionnaireRequest {

	private Long id;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private List<DependentQuestions> dependentQuestionsList;

}
