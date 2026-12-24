package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class PublishCommunityRequest {

	private String communityId;
	private String facebookLink;
	private String twitterLink;
	private String playStoreLink;
	private String appStoreLink;
	private String appVersion;
}
