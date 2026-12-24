package com.dure.imonitor.getinvolved.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class RegistrationQuestionsDTO extends BaseDTO{

	 private Long id;
	    private String communityId;
	    private Long questionId;
	    private Long languageId;
	    private String title;
		private String description;
		private String question;
		private String name;
		private String type;
		private Map<Integer, String> optionMap;
		private Map<Integer, Boolean> hiddenOptions; //new
		private Map<Integer, String> optionLabelMap;
	    private List<QuestionValidations> validations;
	    private Boolean isValidation = Boolean.FALSE;
		private Boolean isMandatory;
		private Boolean isActive;
		private Long sequenceId;
		private JSONArray dependentQuestion;
		private JSONArray dependentOption;
		private String questionCategory = Constants.DEFAULT_QUESTION_CATEGORY;
		private String commonIdentifier;
		private List<String> imageTags;
		private Boolean isVisibleforApp = Boolean.TRUE;

	    public RegistrationQuestionsDTO(Long id, String communityId, Long questionId,
	    		Long languageId, String title, String description,
	    		String question, String name, String type,Map<Integer, String> optionMap,List<QuestionValidations> validations, Boolean isValidation, Boolean isMandatory,
	    		Boolean isActive,Long sequenceId, Date createdDate, Date lastModifiedDate,
	    		String createdBy, String lastModifiedBy , Boolean isVisibleforApp) {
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
	        this.validations = validations;
	        this.isValidation = isValidation;
	        this.isMandatory = isMandatory;
	        this.isActive = isActive;
	        this.sequenceId = sequenceId;
	        this.createdDate = createdDate;
	        this.lastModifiedDate = lastModifiedDate;
	        this.createdBy = createdBy;
	        this.lastModifiedBy = lastModifiedBy;
	        this.isVisibleforApp = isVisibleforApp;
	        
	    }
	    
	    public RegistrationQuestionsDTO(Long id, String communityId, Long questionId,
	    		Long languageId, String title, String description,
	    		String question, String name, String type,Map<Integer, String> optionMap,List<QuestionValidations> validations, Boolean isValidation, Boolean isMandatory,
	    		Boolean isActive,Long sequenceId,JSONArray dependentQuestion,JSONArray dependentOption, String questionCategory, Date createdDate, Date lastModifiedDate,
	    		String createdBy, String lastModifiedBy , Boolean isVisibleforApp) {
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
	        this.validations = validations;
	        this.isValidation = isValidation;
	        this.isMandatory = isMandatory;
	        this.isActive = isActive;
	        this.sequenceId = sequenceId;
	        this.dependentQuestion = dependentQuestion;
	        this.dependentOption = dependentOption;
	        this.questionCategory = questionCategory;
	        this.createdDate = createdDate;
	        this.lastModifiedDate = lastModifiedDate;
	        this.createdBy = createdBy;
	        this.lastModifiedBy = lastModifiedBy;
	        this.isVisibleforApp = isVisibleforApp;
	    }

	    public RegistrationQuestionsDTO(Long id, String communityId, Long questionId,
	    		Long languageId, String title, String description,
	    		String question, String name, String type,Map<Integer, String> optionMap,List<QuestionValidations> validations, Boolean isValidation, Boolean isMandatory,
	    		Boolean isActive,Long sequenceId,JSONArray dependentQuestion,JSONArray dependentOption, String questionCategory, Date createdDate, Date lastModifiedDate,
	    		String createdBy, String lastModifiedBy, String commonIdentifier,List<String> imageTags , Boolean isVisibleforApp) {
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
	        this.validations = validations;
	        this.isValidation = isValidation;
	        this.isMandatory = isMandatory;
	        this.isActive = isActive;
	        this.sequenceId = sequenceId;
	        this.dependentQuestion = dependentQuestion;
	        this.dependentOption = dependentOption;
	        this.questionCategory = questionCategory;
	        this.createdDate = createdDate;
	        this.lastModifiedDate = lastModifiedDate;
	        this.createdBy = createdBy;
	        this.lastModifiedBy = lastModifiedBy;
	        this.commonIdentifier = commonIdentifier;
	        this.imageTags = imageTags;
	        this.isVisibleforApp = isVisibleforApp;
	    }
	    public RegistrationQuestionsDTO(Long id, String communityId, Long questionId,
	    		Long languageId, String title, String description,
	    		String question, String name, String type,Map<Integer, String> optionMap,Map<Integer, String> optionLabelMap,List<QuestionValidations> validations, Boolean isValidation, Boolean isMandatory,
	    		Boolean isActive,Long sequenceId,JSONArray dependentQuestion,JSONArray dependentOption, String questionCategory, Date createdDate, Date lastModifiedDate,
	    		String createdBy, String lastModifiedBy, String commonIdentifier,List<String> imageTags , Boolean isVisibleforApp) {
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
	        this.optionLabelMap=optionLabelMap;
	        this.validations = validations;
	        this.isValidation = isValidation;
	        this.isMandatory = isMandatory;
	        this.isActive = isActive;
	        this.sequenceId = sequenceId;
	        this.dependentQuestion = dependentQuestion;
	        this.dependentOption = dependentOption;
	        this.questionCategory = questionCategory;
	        this.createdDate = createdDate;
	        this.lastModifiedDate = lastModifiedDate;
	        this.createdBy = createdBy;
	        this.lastModifiedBy = lastModifiedBy;
	        this.commonIdentifier = commonIdentifier;
	        this.imageTags = imageTags;
	        this.isVisibleforApp = isVisibleforApp;
	    }
	    
	    public RegistrationQuestionsDTO(
	            Long id, String communityId, Long questionId,
	            Long languageId, String title, String description,
	            String question, String name, String type,
	            Map<Integer, String> optionMap,
	            Map<Integer, Boolean> hiddenOptions,
	            Map<Integer, String> optionLabelMap,
	            List<QuestionValidations> validations,
	            Boolean isValidation, Boolean isMandatory,
	            Boolean isActive, Long sequenceId,
	            JSONArray dependentQuestion, JSONArray dependentOption,
	            String questionCategory,
	            Date createdDate, Date lastModifiedDate,
	            String createdBy, String lastModifiedBy,
	            String commonIdentifier,
	            List<String> imageTags,
	            Boolean isVisibleforApp) {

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
	        this.optionLabelMap = optionLabelMap;
	        this.validations = validations;
	        this.isValidation = isValidation;
	        this.isMandatory = isMandatory;
	        this.isActive = isActive;
	        this.sequenceId = sequenceId;
	        this.dependentQuestion = dependentQuestion;
	        this.dependentOption = dependentOption;
	        this.questionCategory = questionCategory;
	        this.createdDate = createdDate;
	        this.lastModifiedDate = lastModifiedDate;
	        this.createdBy = createdBy;
	        this.lastModifiedBy = lastModifiedBy;
	        this.commonIdentifier = commonIdentifier;
	        this.imageTags = imageTags;
	        this.isVisibleforApp = isVisibleforApp;
	    }

		
		

}
