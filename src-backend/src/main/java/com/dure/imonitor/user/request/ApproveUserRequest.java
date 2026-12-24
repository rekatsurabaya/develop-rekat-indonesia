package com.dure.imonitor.user.request;

import lombok.Data;

@Data 
public class ApproveUserRequest {
	private Long userId;
	private String userName;
	private Boolean isgnpUser = Boolean.FALSE;
}
