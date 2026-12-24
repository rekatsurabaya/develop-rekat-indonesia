package com.dure.imonitor.cms.pojo;


import java.io.Serializable;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class FormDependentQuestions implements Serializable{


	private String selectedOption;
	private Integer questionId;
	private String questionName;
	private String name;
	private String questionType;
    private Map<Integer, String> optionMap;
    private List<QuestionValidations> validations;
    private List<FormDependentQuestions> dependentQuestion;
    private Boolean isValidation = Boolean.FALSE;

}
