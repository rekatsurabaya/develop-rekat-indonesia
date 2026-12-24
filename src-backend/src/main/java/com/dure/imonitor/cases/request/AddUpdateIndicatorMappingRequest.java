package com.dure.imonitor.cases.request;

import java.util.List;

import lombok.Data;

@Data
public class AddUpdateIndicatorMappingRequest {

	private Long id;
	private String indicatorLabel;
	private Boolean isActive;
	private List<String> socialIndicator;
	
	private List<String> tBIndicator;
	
	private String communityId;
	
	private String sttIndicators;
	
	}

