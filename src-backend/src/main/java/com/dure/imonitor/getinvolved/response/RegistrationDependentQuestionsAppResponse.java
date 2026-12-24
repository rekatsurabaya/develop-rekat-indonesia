package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class RegistrationDependentQuestionsAppResponse {

	private Long id;
	private Long parentQuestionId;
	private Long questionId;
	private Long languageId;
	private String title;
	private JSONArray selectedOption;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean>hiddenOptions;
    private Boolean isValidation = Boolean.FALSE;
	private List<QuestionValidations> validations;
	private Boolean isMandatory;
	private List<RegistrationDependentQuestionsAppResponse> dependentQuestionsList;
	private Long sequenceId;
	private Boolean isActive;
	private String commonIdentifier;
	private List<String> imageTags;
	private Boolean isVisibleforApp = Boolean.TRUE;
	
	public RegistrationDependentQuestionsAppResponse(Long id,Long parentQuestionId, Long questionId, Long languageId, String title, JSONArray selectedOption, String question, String type,
			Map<Integer, String> optionMap, Boolean isMandatory,
			List<RegistrationDependentQuestionsAppResponse> dependentQuestionList , Boolean isVisibleforApp) {
		super();
		this.id = id;
		this.parentQuestionId = parentQuestionId;
		this.questionId = questionId;
		this.languageId = languageId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionList;
		this.isVisibleforApp = isVisibleforApp;
	}
	
	public RegistrationDependentQuestionsAppResponse(Long id,Long parentQuestionId, Long questionId, Long languageId, String title, JSONArray selectedOption, String question, String type,
			Map<Integer, String> optionMap, Map<Integer, Boolean> hiddenOptions, Boolean isMandatory,
			List<RegistrationDependentQuestionsAppResponse> dependentQuestionList , Boolean isVisibleforApp) {
		super();
		this.id = id;
		this.parentQuestionId = parentQuestionId;
		this.questionId = questionId;
		this.languageId = languageId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.isMandatory = isMandatory;
		this.dependentQuestionsList = dependentQuestionList;
		this.isVisibleforApp = isVisibleforApp;
	}


	
}
