package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class CommunityExcelGenerationRequest {

	private String communityId;
	private List<String> roleType;
	private Long languageId;
	private Boolean scheduledFlag=Boolean.FALSE;
	private Long roleId;
}
