package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.getinvolved.pojo.DependentQuestions;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class ServiceQuestionnaireRequest {
	private Long id;
	private Long languageId;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String, String> optionLabelMap;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;
	private List<DependentQuestions> dependentQuestionsList;
	private JSONArray dependantQuestions;
	private JSONArray dependentOptions;
	private String commonIdentifier;
	private List<String> imageTags;
	private List<String>audioURL;
	private String chartTitle;
	 private String iconUrlMobile;
	private String colourCode;
	private Boolean isVisibleforApp = Boolean.TRUE;

}
