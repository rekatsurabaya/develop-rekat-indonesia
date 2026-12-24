package com.dure.imonitor.user.request;

import lombok.Data;

@Data	
public class ResetPasswordRequest {

	private String userName;
	private String communityId;
	private String oldPassword;
	private String newPassword;
	private Boolean mobileRequest = Boolean.FALSE;
	private Boolean isgnpUser = Boolean.FALSE;
}
