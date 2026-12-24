package com.dure.imonitor.getinvolved.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.QuestionValidations;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.RegistrationQuestionsDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@Document(collection = "registration_questions")
public class RegistrationQuestions extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "registration_questions_sequence";

	@Transient
	public static final String REGISTRATION_QUESTIONS_ID_SEQUENCE_NAME = "registration_questions_id_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@Indexed
	private Long questionId;

	@Indexed
	private Long languageId;

	private String title;
	private String description;
	private String commonIdentifier;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer, Boolean> hiddenOptions;  //new 
	private Map<Integer,String> optionLabelMap;
	private List<QuestionValidations> validations;
	private Boolean isValidation = Boolean.FALSE;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long sequenceId;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String managingStatus = "Open";
	private String questionCategory = Constants.DEFAULT_QUESTION_CATEGORY;
	private Boolean isExtensionChatQuestion=Boolean.FALSE;
	private List<String> imageTags;
	private Boolean isVisibleforApp = Boolean.TRUE;

	
	public RegistrationQuestionsDTO getRegistrationQuestionsDTO() {
		return new RegistrationQuestionsDTO(id, communityId, questionId, languageId, title, description, question, name,
				type, optionMap,hiddenOptions ,optionLabelMap, validations, isValidation, isMandatory, isActive, sequenceId, dependentQuestion,
				dependentOption, questionCategory, createdDate, lastModifiedDate, createdBy, lastModifiedBy,commonIdentifier,imageTags,isVisibleforApp);
	}

	public RegistrationQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long questionId,
			Long languageId, String title, String description, String question, String name, String type,
			Map<Integer, String> optionMap, Map<Integer, Boolean> hiddenOptions, List<QuestionValidations> validations, Boolean isValidation,
			Boolean isMandatory, Boolean isActive, Long sequenceId, JSONArray dependentQuestion,
			JSONArray dependentOption , Boolean isVisibleforApp) {
		this.id = id;
		this.communityId = communityId;
		this.questionId = questionId;
		this.languageId = languageId;
		this.title = title;
		this.description = description;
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
		this.dependentQuestion = dependentQuestion;
		this.dependentOption = dependentOption;
		this.isVisibleforApp = isVisibleforApp;
	}

	public RegistrationQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long questionId,
			Long languageId, String title, String description, String question, String name, String type,
			Map<Integer, String> optionMap, Map<Integer, Boolean> hiddenOptions, List<QuestionValidations> validations, Boolean isValidation,
			Boolean isMandatory, Boolean isActive, Long sequenceId,Boolean isVisibleforApp) {
		this.id = id;
		this.communityId = communityId;
		this.questionId = questionId;
		this.languageId = languageId;
		this.title = title;
		this.description = description;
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
		this.isVisibleforApp = isVisibleforApp;
	}
	
	public RegistrationQuestions(Long id, @NotBlank @Size(max = 20) String communityId, Long questionId,
			Long languageId, String title, String description, String question, String name, String type,
			Map<Integer, String> optionMap, List<QuestionValidations> validations, Boolean isValidation,
			Boolean isMandatory, Boolean isActive, Long sequenceId,Boolean isVisibleforApp , Map<Integer , Boolean> hiddenOptions) {
		this.id = id;
		this.communityId = communityId;
		this.questionId = questionId;
		this.languageId = languageId;
		this.title = title;
		this.description = description;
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
		this.isVisibleforApp = isVisibleforApp;
		
	}

	public RegistrationQuestions() {

	}



}
