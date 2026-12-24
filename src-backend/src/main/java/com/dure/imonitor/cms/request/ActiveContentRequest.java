package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class ActiveContentRequest {

	private String communityId;
	private Long contentId;
	private Long parentId;
	private Integer languageId;
	private Boolean isActive;
	private Boolean dateWiseData = Boolean.FALSE; 
}
