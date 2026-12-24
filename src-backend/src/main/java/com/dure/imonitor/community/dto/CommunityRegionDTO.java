package com.dure.imonitor.community.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CommunityRegionDTO {
	
	private long id;

	private String communityId;
	
	private String name;
	
	private boolean isactive;

}
