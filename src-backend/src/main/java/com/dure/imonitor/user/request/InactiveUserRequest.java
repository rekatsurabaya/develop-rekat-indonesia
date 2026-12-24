package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class InactiveUserRequest {
	
	private Long userId;
	private Boolean isactive;
	private String communityId;
	private Boolean deleteAccountFlag=Boolean.FALSE;
}
