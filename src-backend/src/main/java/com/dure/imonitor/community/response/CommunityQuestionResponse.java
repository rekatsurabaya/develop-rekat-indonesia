package com.dure.imonitor.community.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommunityQuestionResponse {

	private Long id;
	
	private String communityId;
	
	private Long questionId;
	
	private String questionName;
	
	private String questionType;
	
	private Map<Integer,String> optionMap;

	private Long languageId;
	
	private Boolean isactive = Boolean.TRUE;

	
}