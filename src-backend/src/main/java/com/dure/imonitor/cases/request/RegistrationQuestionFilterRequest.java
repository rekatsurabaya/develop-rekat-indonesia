package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class RegistrationQuestionFilterRequest {

	private Long contentId;
	private String communityId;
	private Integer languageId;
}
