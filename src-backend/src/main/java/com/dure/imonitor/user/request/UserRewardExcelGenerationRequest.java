package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class UserRewardExcelGenerationRequest {

	private String communityId;
	Boolean scheduledFlag=Boolean.FALSE;
}
