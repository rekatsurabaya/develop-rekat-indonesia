package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class DefineViewTypeForContentListRequest {

	private String communityId;
	private Long contentId;
	private Long viewId;
	private String viewType;
	
}