package com.dure.imonitor.cms.pojo;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class FormQuestions implements Serializable{

	
	public static final String SEQUENCE_NAME = "registrationform_questions_sequence";
	
	private Integer questionId;
	private String questionName;
	private String name;
	private String questionType;
    private Map<Integer, String> optionMap;
    private List<FormDependentQuestions> dependentQuestion;
    private List<QuestionValidations> validations;
    private Boolean isValidation = Boolean.FALSE;
}
