package com.dure.imonitor.community.response;
import lombok.Data;

@Data
public class IdentifyUserTypeResponse {

	private Boolean resetPin = Boolean.FALSE;
	private Boolean pinExpired = Boolean.FALSE;
	private Boolean alreadyUser = Boolean.FALSE;
	private Boolean isUserApproved = Boolean.FALSE;
	private Boolean isUserDeclined = Boolean.FALSE;
	
}
