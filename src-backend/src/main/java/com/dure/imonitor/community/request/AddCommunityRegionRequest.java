package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.Region;

import lombok.Data;

@Data
public class AddCommunityRegionRequest {
	
	private Long id;

	private String communityId;
		
	private Long languageId;
	
	private List<Region> regionList;

}
