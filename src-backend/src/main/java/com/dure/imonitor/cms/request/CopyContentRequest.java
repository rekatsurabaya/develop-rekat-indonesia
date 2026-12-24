package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class CopyContentRequest {

	private String communityId;
	private Integer defaultLanguageId;
	private Integer targetLanguageId;
	private String contentType;
	private String targetCommunityId;
	
}
