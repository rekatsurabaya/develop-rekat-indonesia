package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@NoArgsConstructor
public class ServiceQuestionnaireResponse {

	private Long id;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String, String> optionLabelMap;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private Long sequenceId;
	private JSONArray dependentQuestions;
	private JSONArray dependentOptions;
	private List<DependentQuestionsResponse> dependentQuestionsList;
	private Long serviceId;
	private String commonIdentifier;
	private List<String> imageTags;
	private List<String>audioURL;
	private String iconUrlMobile;
	private String colourCode;
	private Boolean isVisibleforApp =Boolean.TRUE;
	
	
	public ServiceQuestionnaireResponse(Long id, String title, String description, String question, String type,
			Map<String, String> optionMap, Map<String , Boolean> hiddenOptions, Map<String, String> optionLabelMap , Boolean isMandatory, Boolean isActive,
			Long sequenceId, JSONArray dependentQuestions, JSONArray dependentOptions,
			List<DependentQuestionsResponse> dependentQuestionsList,String commonIdentifier,List<String> imageTags,List<String> audioURL,String iconUrlMobile,String colourCode, Boolean isVisibleforApp) {
		super();
		this.id = id;
		this.title = title;
		this.description = description;
		this.question = question;
		this.type = type;
		this.optionMap = optionMap;
		this.hiddenOptions = hiddenOptions;
		this.optionLabelMap = optionLabelMap;
		this.isMandatory = isMandatory;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.dependentQuestions = dependentQuestions;
		this.dependentOptions = dependentOptions;
		this.dependentQuestionsList = dependentQuestionsList;
		this.commonIdentifier = commonIdentifier;
		this.imageTags=imageTags;
		this.audioURL = audioURL;
		this.iconUrlMobile = iconUrlMobile;
		this.colourCode = colourCode;
		this.isVisibleforApp = isVisibleforApp;
	}
	

}
