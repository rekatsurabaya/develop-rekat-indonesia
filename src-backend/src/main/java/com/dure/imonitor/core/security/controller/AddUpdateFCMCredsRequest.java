package com.dure.imonitor.core.security.controller;

import lombok.Data;
@Data
public class AddUpdateFCMCredsRequest {
	
    private Long id;
	private String communityId;
	private String type;
	private String projectId;
	private String privateKeyId;
	private String privateKey;
	private String clientEmail;
	private String clientId;
	private String authUri;
	private String tokenUri;
	private String authProviderX5CertUrl;
	private String clientX509CertUrl;
	private String universeDomain;

}
