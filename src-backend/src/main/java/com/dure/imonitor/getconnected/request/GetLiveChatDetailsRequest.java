package com.dure.imonitor.getconnected.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class GetLiveChatDetailsRequest {
	@NotNull
	private String communityId;
	
	Long userId;
	String status;
	

}
