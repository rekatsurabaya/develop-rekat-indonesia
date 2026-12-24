package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetServiceDataByUserRegistrationQuestionRequest {

	private String communityId;
	private Long userRegistrationQuestionId;
	private String userRegistrationQuestionIdResponse;
}
