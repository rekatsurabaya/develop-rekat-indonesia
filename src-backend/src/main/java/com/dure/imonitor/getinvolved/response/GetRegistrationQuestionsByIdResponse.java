package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class GetRegistrationQuestionsByIdResponse {

	private Long id;
	private String title;
	private String description;
	private Long questionId;
	private Long subquestionId;
	private Long dependentQuestionId;
	private String question;
	private JSONArray selectedOption;
	private String name;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean> hiddenOptions;
    private Boolean isValidation = Boolean.FALSE;
	private List<QuestionValidations> validations;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long languageId;
	private Long sequenceId;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String questionCategory;
	private String commonIdentifier;
	private List<String> imageTags;
	private Boolean isVisibleforApp = Boolean.TRUE;

	public GetRegistrationQuestionsByIdResponse() {
	}

	

}
