package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireResponse {

	private Long id;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private List<DependentQuestionsResponse> dependentQuestionsList;

}
