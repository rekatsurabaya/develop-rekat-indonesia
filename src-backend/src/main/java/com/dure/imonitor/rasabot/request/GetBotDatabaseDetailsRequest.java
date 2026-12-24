package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetBotDatabaseDetailsRequest {
	
	

	private String communityId;
	
	private String botType;

	public GetBotDatabaseDetailsRequest( String communityId, String botType) {
		super();
		
		this.communityId = communityId;
		this.botType = botType;
	}

	public GetBotDatabaseDetailsRequest() {
		
		// TODO Auto-generated constructor stub
	}
	
	
}
