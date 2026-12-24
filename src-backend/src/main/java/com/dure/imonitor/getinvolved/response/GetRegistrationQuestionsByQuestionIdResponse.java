package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class GetRegistrationQuestionsByQuestionIdResponse {

	private Long id;
	private String title;
	private String description;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer, Boolean> hiddenOptions;
    private Boolean isValidation = Boolean.FALSE;
	private List<QuestionValidations> validations;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long languageId;
	private Long sequenceId;
	private List<RegistrationDependentQuestionsResponse> dependentQuestionsList;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String questionCategory;
	private List<String> imageTags;
	private Boolean isVisibleforApp = Boolean.TRUE;
	
	public GetRegistrationQuestionsByQuestionIdResponse(Long id, String title, String description, String question,
			String name, String type, Map<Integer, String> optionMap, Boolean isValidation,
			List<QuestionValidations> validations, Boolean isMandatory, Boolean isActive, Long languageId,
			Long sequenceId, List<RegistrationDependentQuestionsResponse> dependentQuestionsList,
			JSONArray dependentQuestion, JSONArray dependentOption) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.isValidation = isValidation;
		this.validations = validations;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.languageId = languageId;
		this.sequenceId = sequenceId;
		this.dependentQuestionsList = dependentQuestionsList;
		this.dependentQuestion = dependentQuestion;
		this.dependentOption = dependentOption;
	}

	public GetRegistrationQuestionsByQuestionIdResponse(Long id, String title, String description, String question,
			String name, String type, Map<Integer, String> optionMap, Boolean isValidation,
			List<QuestionValidations> validations, Boolean isMandatory, Boolean isActive, Long languageId,
			Long sequenceId,String questionCategory, List<RegistrationDependentQuestionsResponse> dependentQuestionsList,
			List<String> imageTags) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.isValidation = isValidation;
		this.validations = validations;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.languageId = languageId;
		this.sequenceId = sequenceId;
		this.questionCategory = questionCategory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.imageTags = imageTags;
	}
	
	public GetRegistrationQuestionsByQuestionIdResponse(Long id, String title, String description, String question,
			String name, String type, Map<Integer, String> optionMap, Map<Integer ,Boolean> hiddenOptions, Boolean isValidation,
			List<QuestionValidations> validations, Boolean isMandatory, Boolean isActive, Long languageId,
			Long sequenceId,String questionCategory, List<RegistrationDependentQuestionsResponse> dependentQuestionsList,
			List<String> imageTags , Boolean isVisibleforAp) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.isValidation = isValidation;
		this.validations = validations;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.languageId = languageId;
		this.sequenceId = sequenceId;
		this.questionCategory = questionCategory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.imageTags = imageTags;
		this.isVisibleforApp = isVisibleforApp;
	}


	
	
	public GetRegistrationQuestionsByQuestionIdResponse() {
		
	}

	



}
