package com.dure.imonitor.community.response;

import java.util.ArrayList;

import lombok.Data;

@Data
public class CommunityListResponse {

	private String communityId;
	private String communityName;
	private String image;
	
	private ArrayList<String> tags;
	private String templateTitle;
	
	private String templateDescription;
	public CommunityListResponse(String communityId, String communityName) {
		super();
		this.communityId = communityId;
		this.communityName = communityName;
	}
	public CommunityListResponse() {
		
	}
}
