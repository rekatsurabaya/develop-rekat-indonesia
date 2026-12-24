package com.dure.imonitor.community.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddServerConfigurationRequest {
	private String communityId;
	private String communityName;
	private String googleMapKey;
	private String apiKey;
	private String mobileGoogleKey;
	private String backendGoogleKey;
	private String authDomain;
	private String databaseURL;
	private String projectId;
	private String storageBucket;
	private String messagingSenderId;
	private String appId;
	private String measurementId;
	private String serverKey;

}
