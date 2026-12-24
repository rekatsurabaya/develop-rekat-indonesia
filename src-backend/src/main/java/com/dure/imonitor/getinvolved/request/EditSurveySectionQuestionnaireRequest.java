package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class EditSurveySectionQuestionnaireRequest {

	private Long id;
	private Long languageId;
	private String title;
	private String description;
	private String question;
	private String type;
	private String questionIndicator; //added for unaids for identifying the category(Availablity,Accesibility etc)
	private Map<String, String> optionMap;
	private Map<String ,  Boolean> hiddenOptions;
	private Map<String,Integer>optionWeightageMap;
	
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private List<EditSurveyDependentQuestionsRequest> dependentQuestionsList;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String commonIdentifier;
    private List<String> imageTags;
    private Set<String> terminateQues;
    private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private String chartTitle;
	private Boolean isVisibleforApp = Boolean.TRUE;

	

}
