package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class ExecuteBotDataJobRequest {

	private String communityId;
	
	private Boolean sendEmail = Boolean.FALSE;
}
