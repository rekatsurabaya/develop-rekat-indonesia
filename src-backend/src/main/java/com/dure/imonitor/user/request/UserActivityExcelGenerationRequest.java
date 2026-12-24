package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class UserActivityExcelGenerationRequest {

	private String communityId;

	
	Boolean scheduledFlag=Boolean.FALSE;

	
}
