package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class CaseFeedbackRequest {

	private String communityId;
	private Long caseId;
	private String review;
}
