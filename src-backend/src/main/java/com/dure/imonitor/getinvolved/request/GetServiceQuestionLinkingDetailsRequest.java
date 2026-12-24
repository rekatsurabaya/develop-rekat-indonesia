package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetServiceQuestionLinkingDetailsRequest {

	private Long serviceId;
	
	private Long questionId;
}
