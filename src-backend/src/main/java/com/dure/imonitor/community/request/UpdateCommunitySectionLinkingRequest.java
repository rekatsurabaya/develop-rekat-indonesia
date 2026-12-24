package com.dure.imonitor.community.request;

import java.util.HashMap;

import lombok.Data;

@Data
public class UpdateCommunitySectionLinkingRequest {
	private Long id;
	private String communityId;
	private Long sectionId;
	private String sectionName;
	private HashMap<String,String> keyValueMap = new HashMap<>();
	private Boolean isActive = Boolean.TRUE;
}
