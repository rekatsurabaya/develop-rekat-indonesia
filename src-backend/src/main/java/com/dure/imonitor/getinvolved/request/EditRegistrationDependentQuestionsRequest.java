package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cms.pojo.QuestionValidations;

import lombok.Data;

@Data
public class EditRegistrationDependentQuestionsRequest {

	private Long id;
	private String title;
	private String selectedOption;
	private String question;
	private String name;
	private Long subQuestionId;
	private Long dependentQuestionId;
	private String type;
	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean> hiddenOptions;
    private List<QuestionValidations> validations;
    private Boolean isValidation = Boolean.FALSE;
	private Boolean isMandatory = Boolean.FALSE;
	private List<EditRegistrationDependentQuestionsRequest> childQuestionList;

}
