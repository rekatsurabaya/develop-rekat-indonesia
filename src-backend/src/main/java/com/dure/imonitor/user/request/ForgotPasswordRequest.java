package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class ForgotPasswordRequest {

	private String userName;
	private List<String> communityId;
	private Boolean changePasswordForCommunities = Boolean.FALSE;
	private Boolean mobileRequest = Boolean.FALSE;
	private Boolean isgnpUser = Boolean.FALSE;
	
}
