package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserRegistrationInfoByUserIdRequest {
	private Long userId;
	private String facility;
	private String communityId;
	private Long languageId;
}
