package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class VerifyUserRequest {
	private String textMsg;
	private String socialChannel;
	private String mobileNumber;
	private String communityId;
	private Long languageId;
	private String nickName;
}
