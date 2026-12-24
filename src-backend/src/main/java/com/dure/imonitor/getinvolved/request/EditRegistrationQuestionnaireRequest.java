package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;
import com.dure.imonitor.core.constants.Constants;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class EditRegistrationQuestionnaireRequest {
	private Long id;
	private Long languageId;
	private String title;
	private String commonIdentifier;
	private String description;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer, Boolean> hiddenOptions;  //new 
	private Map<Integer,String> optionLabelMap;
	private Map<Integer, String> colorMap;
    private List<QuestionValidations> validations;
    private Boolean isValidation = Boolean.FALSE;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String questionCategory = Constants.DEFAULT_QUESTION_CATEGORY;
	private List<String> imageTags;
	private Boolean isVisibleforApp = Boolean.TRUE;

}
