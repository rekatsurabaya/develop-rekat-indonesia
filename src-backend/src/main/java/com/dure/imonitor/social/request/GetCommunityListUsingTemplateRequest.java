package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class GetCommunityListUsingTemplateRequest {

	private String communityId;
	private String templateType;
}
