package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetSurveySectionQuestionsByIdResponse {

	private Long id;
	private Long languageId;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap;
	private Boolean isMandatory;
	private Long sequenceId;
	private List<DependentQuestionsResponse> dependentQuestionsList;
	private List<String> imageTags;
	private Boolean isVisibleforApp = Boolean.TRUE;
}
