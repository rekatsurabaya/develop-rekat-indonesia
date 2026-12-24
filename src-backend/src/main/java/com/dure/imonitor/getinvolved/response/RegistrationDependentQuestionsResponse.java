package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationDependentQuestionsResponse {

	private Long id;
	private Long questionId;
	private Long languageId;
	private Long subQuestionId;
	private Long dependentQuestionId;
	private String title;
	private JSONArray selectedOption;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
    private Map<Integer, Boolean> hiddenOptions; //  new 
	private Map<Integer, String> optionLabelMap;
    private Boolean isValidation = Boolean.FALSE;
	private List<QuestionValidations> validations;
	private Boolean isMandatory;
	private List<RegistrationDependentQuestionsResponse> dependentQuestionsList;
	private Long sequenceId;
	private Boolean isActive;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private Boolean getIsMandatory;
	private String commonIdentifier;
	private List<String> imageTags;
	private Boolean  isVisibleforApp  = Boolean.TRUE;
	
	public RegistrationDependentQuestionsResponse(Long id, Long questionId, Long languageId, Long subQuestionId,
			Long dependentQuestionId, String title, JSONArray selectedOption, String question, String name, String type,
			Map<Integer, String> optionMap, Boolean isValidation, List<QuestionValidations> validations,
			Boolean isMandatory, List<RegistrationDependentQuestionsResponse> dependentQuestionsList, Long sequenceId,
			Boolean isActive,String commonIdentifier,List<String> imageTags ,  Boolean isVisibleforApp) {
		this.id = id;
		this.questionId = questionId;
		this.languageId = languageId;
		this.subQuestionId = subQuestionId;
		this.dependentQuestionId = dependentQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.isValidation = isValidation;
		this.validations = validations;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.commonIdentifier = commonIdentifier;
		this.imageTags = imageTags;
		this.isVisibleforApp =isVisibleforApp;
	}

	public RegistrationDependentQuestionsResponse(Long id, Long questionId, Long languageId, Long subQuestionId,
			Long dependentQuestionId, String title, JSONArray selectedOption, String question, String name, String type,
			Map<Integer, String> optionMap, Boolean isValidation, List<QuestionValidations> validations,
			Boolean isMandatory, List<RegistrationDependentQuestionsResponse> dependentQuestionsList, Long sequenceId,
			Boolean isActive, JSONArray dependentQuestion, JSONArray dependentOption,String commonIdentifier,List<String> imageTags , Boolean  isVisibleforApp) {
		this.id = id;
		this.questionId = questionId;
		this.languageId = languageId;
		this.subQuestionId = subQuestionId;
		this.dependentQuestionId = dependentQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.isValidation = isValidation;
		this.validations = validations;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.dependentQuestion = dependentQuestion;
		this.dependentOption = dependentOption;
		this.commonIdentifier = commonIdentifier;
		this.imageTags = imageTags;
		this.isVisibleforApp = isVisibleforApp;
	}

	public RegistrationDependentQuestionsResponse(Long id, Long questionId, Long languageId, Long subQuestionId,
			Long dependentQuestionId, String title, JSONArray selectedOption, String question, String name, String type,
			Map<Integer, String> optionMap, Map<Integer, Boolean> hiddenOptions,Boolean isValidation, List<QuestionValidations> validations,
			Boolean isMandatory, List<RegistrationDependentQuestionsResponse> dependentQuestionsList, Long sequenceId,
			Boolean isActive,String commonIdentifier,List<String> imageTags ,  Boolean isVisibleforApp) {
		this.id = id;
		this.questionId = questionId;
		this.languageId = languageId;
		this.subQuestionId = subQuestionId;
		this.dependentQuestionId = dependentQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.isValidation = isValidation;
		this.validations = validations;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionsList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.commonIdentifier = commonIdentifier;
		this.imageTags = imageTags;
		this.isVisibleforApp =isVisibleforApp;
	}

	


	

	

	
	
}
