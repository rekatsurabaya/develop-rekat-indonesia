package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetQuestionsByIdForDashboardResponse {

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
	private Map<String, String> optionLabelMap;
	private JSONArray selectedOption;
	private Boolean isMandatory;
	private Long sequenceId;
	private JSONArray dependentQuestion;
	private JSONArray dependentOption;
	private String commonIdentifier;
	private List<String> imageTags;
	private List<String>audioURL;
	private String chartTitle;
	private String iconUrlMobile;
	private String colourCode;
	private Boolean isVisibleforApp;
	
	
}
