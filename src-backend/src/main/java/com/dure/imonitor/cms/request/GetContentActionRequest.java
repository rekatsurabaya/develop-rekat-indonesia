package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class GetContentActionRequest {
	
	private Long contentId;
	private String communityId;
	private Integer languageId;
}
