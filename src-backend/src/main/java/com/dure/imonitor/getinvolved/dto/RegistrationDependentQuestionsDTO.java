package com.dure.imonitor.getinvolved.dto;

import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.index.Indexed;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.Data;

@Data
public class RegistrationDependentQuestionsDTO {

	private Long id;
	
	@Indexed
	private Long languageId;

	@Indexed
	private Long questionId;
	
	@Indexed
	private Long subQuestionId;
	
	@Indexed
	private Long dependentSubQuestionId;
	
	private String title;

	private String selectedOption;

	private String question;
	
	private String name;

	private String type;

	private Map<String, String> optionMap;
	
	private Map<Integer , Boolean> hiddenOptions;
	
	private Boolean isMandatory = Boolean.FALSE;
	
	private Boolean isActive = Boolean.TRUE;


    private List<QuestionValidations> validations;
    
    private Boolean isValidation = Boolean.FALSE;
    private Boolean isVisibleforApp = Boolean.TRUE;

}
