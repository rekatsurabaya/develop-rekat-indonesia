package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class ChangeComponentSequenceRequest {

	private String communityId;

	private String section;
	
	private Long parentComponentId;
	
	private List<Long> childComponentIdList;
}
