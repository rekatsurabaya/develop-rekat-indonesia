package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class RegisterUserAndGetEnabledRequest {

	private String communityId;
	private String channel;
	private String first_name;
	private String last_name;
	private String gender;

	

}
