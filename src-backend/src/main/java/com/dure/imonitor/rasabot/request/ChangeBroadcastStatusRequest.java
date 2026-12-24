package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class ChangeBroadcastStatusRequest {

	private String communityId;
	
	private Long userId;
	
	private Long applicantId;
	
	private String socialUID;
	
	private Long broadCastId;
	
	private Boolean readStatus;

}
