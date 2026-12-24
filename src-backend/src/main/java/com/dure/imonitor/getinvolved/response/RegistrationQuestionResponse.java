package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationQuestionResponse {


	private Long id;
	private Long questionId;
	private String title;
	private String description;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer ,Boolean> hiddenOptions;
	private Map<Integer, String> optionLabelMap;
    private Boolean isValidation = Boolean.FALSE;
	private List<QuestionValidations> validations;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long languageId;
	private Long sequenceId;
	private String questionCategory;
	private List<RegistrationDependentQuestionsResponse> dependentQuestionsList;
	private String commonIdentifier;
	private List<String> imageTags;
    private Boolean isVisibleforApp = Boolean.TRUE;
	
}


 