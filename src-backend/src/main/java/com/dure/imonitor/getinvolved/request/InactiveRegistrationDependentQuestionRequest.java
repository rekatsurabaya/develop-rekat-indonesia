package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class InactiveRegistrationDependentQuestionRequest {

	private Long subQuestionId;
	private Boolean isActive;
}
