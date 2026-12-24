package com.dure.imonitor.user.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class GetUserForLiveChatListRequest {
	
	@NotNull
	private String communityId;
	
	private Boolean true1=Boolean.TRUE;
	

}
