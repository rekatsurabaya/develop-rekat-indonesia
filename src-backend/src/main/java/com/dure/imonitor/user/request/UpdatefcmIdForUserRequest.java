package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class UpdatefcmIdForUserRequest {

	private Long userId;
	private String fcmId;
	private String communityId;
}
