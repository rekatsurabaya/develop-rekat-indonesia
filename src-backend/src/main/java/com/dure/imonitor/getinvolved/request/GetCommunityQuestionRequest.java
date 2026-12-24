package com.dure.imonitor.getinvolved.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCommunityQuestionRequest {
	
	private String communityId;
	private Long languageId;
	private String questionCategory;
	private String subType;
	private String fetchType;
}
