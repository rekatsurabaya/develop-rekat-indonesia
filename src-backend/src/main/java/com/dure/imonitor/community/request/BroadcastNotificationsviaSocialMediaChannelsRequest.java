package com.dure.imonitor.community.request;

import java.util.List;

import lombok.Data;

@Data
public class BroadcastNotificationsviaSocialMediaChannelsRequest {
	
	private String communityId;
	
	private List<Long> userIdList;
	
	private String message;
	

}
