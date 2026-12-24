package com.dure.imonitor.community.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CommunitySupportLinkingDTO {

	private Long id;
	
	private String communityId;
	
	private Long supportId;
	
	private String supportName;
	
	private String supportDescription;
}
