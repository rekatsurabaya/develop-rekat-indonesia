package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class CommunicationDetails {
	
	private String fcmId;
	private String channel;
	private String snatchbotUserId;
	private String socialUID;

	public CommunicationDetails(String channel) {
		super();
		
		this.channel = channel;
		
	}
	public CommunicationDetails() {
		super();
	}	
}
