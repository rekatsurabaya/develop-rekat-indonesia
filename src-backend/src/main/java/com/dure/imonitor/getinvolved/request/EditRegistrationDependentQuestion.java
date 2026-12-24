package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class EditRegistrationDependentQuestion {

	private Long languageId;
    private String title;
	private JSONArray selectedOption;
	private String question;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer, Boolean> hiddenOptions;
	private Map<Integer, String> optionLabelMap;
	private Boolean isMandatory = Boolean.FALSE;
    private List<QuestionValidations> validations;
    private Boolean isValidation = Boolean.FALSE;
    private String commonIdentifier;
    private List<String> imageTags;
    private Boolean isVisibleforApp = Boolean.TRUE;

}
