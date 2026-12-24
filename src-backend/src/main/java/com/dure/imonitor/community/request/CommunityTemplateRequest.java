package com.dure.imonitor.community.request;

import java.util.ArrayList;

import lombok.Data;

@Data
public class CommunityTemplateRequest {


    private String communityId;
    
	private ArrayList<String> tags;

	private String image;
    
	private String title;
	
	private String description;
	
	private Boolean isTemplateConfigured;
}


