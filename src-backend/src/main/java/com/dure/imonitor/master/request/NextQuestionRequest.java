package com.dure.imonitor.master.request;

import java.util.Map;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NextQuestionRequest {
	
	@NotNull
	private String communityId;
	
	@NotNull
	private Long userId;
	
	private String socialUID;
	
	private Long questionId;
	
	private Map<Integer, String> optionMap;
	
	private String Body;
	
	private Long languageId;
	
	
	
}
