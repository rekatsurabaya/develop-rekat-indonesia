package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class GetRoleWiseContentRequest {

	private Long contentId;
	private String communityId;
	private Integer languageId;
	private Long roleId;
	private Long userId;
	private Boolean dateWiseData = Boolean.FALSE;
}
