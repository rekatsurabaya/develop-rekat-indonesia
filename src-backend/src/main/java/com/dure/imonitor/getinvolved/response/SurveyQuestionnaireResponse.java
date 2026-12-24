package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SurveyQuestionnaireResponse {

	private Long id;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap; //recently added
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long sequenceId;
	private List<DependentQuestionsResponse> dependentQuestionsList;
	private String questionIndicator;
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
	private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
	private String questionIdentifier;
	private  Boolean isVisibleforApp = Boolean.TRUE;

	

}
