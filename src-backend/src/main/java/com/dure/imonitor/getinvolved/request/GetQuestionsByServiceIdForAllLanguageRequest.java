package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetQuestionsByServiceIdForAllLanguageRequest {
	private String communityId;
	private Long serviceId;
}
