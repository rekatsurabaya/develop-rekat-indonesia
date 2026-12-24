package com.dure.imonitor.user.pojo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;


@Data
public class RegistrationInfo {

	private Integer questionId;
	private String questionName;
	private String name;
	private String questionType;
    private Map<Integer, String> optionMap;
    private List<String> response = new ArrayList<String>();
    private String questionCategory = Constants.DEFAULT_QUESTION_CATEGORY;
    private List<RegistrationInfo> dependentQuestionsList;
    private Long referenceRegistrationQuestionId;   /// to merge dependent question inside of RegistrationQuestionId in bot api (registration questions)
	private Long referenceRegistrationSubQuestionId;   /// to merge dependent question inside of RegistrationSectionQuestionId in bot api (registration questions)
    private Long referenceRegistrationDependentSubQuestionId;   /// to merge dependent question inside of RegistrationSectionQuestionId in bot api (registration questions)
    private Boolean dependentQuestionFlag = Boolean.FALSE; //bot changes
    private List<String> selectedOption = new ArrayList<String>(); //bot changes
    private String botQuestionName;
    private Long parentId;
    private String questionHeirarchy;
    private String commonIdentifier;
    private Boolean isMandatory;
	
    
}