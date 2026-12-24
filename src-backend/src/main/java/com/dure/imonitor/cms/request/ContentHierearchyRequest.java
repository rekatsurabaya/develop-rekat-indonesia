package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class ContentHierearchyRequest {
	
	private String communityId;
	
	private Integer languageId;
	
	private Long contentId;
	
	private Long roleId;

	public ContentHierearchyRequest() {
	}
}
