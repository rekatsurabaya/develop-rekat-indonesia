package com.dure.imonitor.getinvolved.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CloneRegistrationQuestionRequest {

	private String targetCommunityId;
	private String communityId;
	private Long languageId;
	
}
