package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class ContentSearchRequest {
	private String communityId;
	private Integer languageId;
	private String term;
	private Integer limit;
}
