package com.dure.imonitor.getinvolved.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCommunityCategoryQuestionByIdList {
	
	private Long id;
	private Long questionId;
	private String title;
	private String description;
	private String questionName;
	private String questionType;
	private String questionCategory;
	private String subType;
	private Map<Integer, String> optionMap;
	private Map<Integer, String> colorMap;
	private Boolean isActive = Boolean.TRUE;
	private Long languageId;
	private Long sequenceId;
	
	
	public GetCommunityCategoryQuestionByIdList() {
		
	}
}


