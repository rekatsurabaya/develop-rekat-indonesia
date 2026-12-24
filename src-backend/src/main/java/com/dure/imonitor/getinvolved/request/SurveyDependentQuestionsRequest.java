package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class SurveyDependentQuestionsRequest {

    private Long languageId;
	private String title;
	private JSONArray selectedOption;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String,Integer> weightageOptionMap;
	private Boolean isMandatory = Boolean.FALSE;
	private List<SurveyDependentQuestionsRequest> childQuestionList;
	private String questionIndicator; //added for unaids for identifying the category(Availablity,Accesibility etc)
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
    private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private String chartTitle;
	private Boolean isVisibleforApp = Boolean.TRUE;


}
