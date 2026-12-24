package com.dure.imonitor.community.request;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class SaveAdherenceQuestionsResponseRequest {

	private Long userId;
	
	private String socialUID;
	
	private Long adherenceJobId;

	private String questionCategory;
	
	private String subType;
	
	private Long questionId;
	
	private String questionName;
	
	private Map<Integer, String> optionMap;

	private List<Object> response;
	
	private String comments;
	
	private Long languageId;
	
}
