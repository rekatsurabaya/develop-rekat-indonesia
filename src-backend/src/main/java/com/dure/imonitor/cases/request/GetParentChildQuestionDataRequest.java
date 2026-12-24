package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetParentChildQuestionDataRequest {
	private String communityId;
	private Long serviceId;
}
