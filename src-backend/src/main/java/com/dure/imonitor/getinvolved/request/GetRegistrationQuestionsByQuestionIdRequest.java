package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetRegistrationQuestionsByQuestionIdRequest {

	private String communityId;
	private Long languageId;
	private Long questionId;
	private Long subQuestionId;

}
