package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.QuestionValidations;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@Document(collection = "registration_dependent_questions")
public class RegistrationDependentQuestions extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "registration_dependent_questions_sequence";
	

    @Transient
    public static final String REGISTRATION_SUBQUESTION_ID_SEQUENCE_NAME = "registration_subquestionsid_sequence";

	@Id
	@Indexed(unique = true)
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

	private JSONArray selectedOption;


	private String question;
	
	private String name;

	private String type;

	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean> hiddenOptions;//new


	private Map<Integer, String> optionLabelMap;
	
    private List<QuestionValidations> validations;
    
    private Boolean isValidation = Boolean.FALSE;
	
	private Boolean isMandatory = Boolean.FALSE;
	
	private Boolean isActive = Boolean.TRUE;
	
	private Long sequenceId;

	private String managingStatus = "Open";
	
	private String communityId;
	
	private String commonIdentifier;
	
	private List<String> imageTags;
	
	private Boolean isVisibleforApp = Boolean.TRUE;

	public RegistrationDependentQuestions() {
	}



	public RegistrationDependentQuestions(Long id, Long languageId, Long questionId, Long subQuestionId,
			Long dependentSubQuestionId, String title, JSONArray selectedOption, String question, String name,
			String type, Map<Integer, String> optionMap, List<QuestionValidations> validations, Boolean isValidation,
			Boolean isMandatory, Boolean isActive, Long sequenceId, String managingStatus, String communityId , Boolean  isVisibleforApp) {
		super();
		this.id = id;
		this.languageId = languageId;
		this.questionId = questionId;
		this.subQuestionId = subQuestionId;
		this.dependentSubQuestionId = dependentSubQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.validations = validations;
		this.isValidation = isValidation;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.managingStatus = managingStatus;
		this.communityId = communityId;
		this.isVisibleforApp =isVisibleforApp;
	}
	
	
	public RegistrationDependentQuestions(Long id, Long languageId, Long questionId, Long subQuestionId,
			Long dependentSubQuestionId, String title, JSONArray selectedOption, String question, String name,
			String type, Map<Integer, String> optionMap, Map<Integer, Boolean> hiddenOptions,List<QuestionValidations> validations, Boolean isValidation,
			Boolean isMandatory, Boolean isActive, Long sequenceId, String managingStatus, String communityId , Boolean  isVisibleforApp) {
		super();
		this.id = id;
		this.languageId = languageId;
		this.questionId = questionId;
		this.subQuestionId = subQuestionId;
		this.dependentSubQuestionId = dependentSubQuestionId;
		this.title = title;
		this.selectedOption = selectedOption;
		this.question = question;
		this.name = name;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.validations = validations;
		this.isValidation = isValidation;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.managingStatus = managingStatus;
		this.communityId = communityId;
		this.isVisibleforApp =isVisibleforApp;
	}
}
