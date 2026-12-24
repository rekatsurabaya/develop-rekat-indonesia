package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class GetContentForDashboardRequest {

	private Long contentId;
	private String communityId;
	private Integer languageId;
	private Boolean dateWiseData = Boolean.FALSE;
	private Long roleId;
}