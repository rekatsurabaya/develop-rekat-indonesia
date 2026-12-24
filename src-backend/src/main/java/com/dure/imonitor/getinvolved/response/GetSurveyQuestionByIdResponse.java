package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSurveyQuestionByIdResponse {


	private Long id;
	private Long questionId;
	private Long subQuestionId;
	private Long dependentSubQuestionId;
	private Long languageId;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap;
	private JSONArray selectedOption;
	private Boolean isMandatory;
	private Long sequenceId;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String questionIndicator;
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
	private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
	private String chartTitle;
	private Boolean isVisibleforApp = Boolean.TRUE;

}
