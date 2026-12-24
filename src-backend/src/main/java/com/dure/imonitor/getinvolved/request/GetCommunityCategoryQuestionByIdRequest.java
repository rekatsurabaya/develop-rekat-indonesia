package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetCommunityCategoryQuestionByIdRequest {

	private String communityId;
	private Long languageId;
	private Long questionId;
}
