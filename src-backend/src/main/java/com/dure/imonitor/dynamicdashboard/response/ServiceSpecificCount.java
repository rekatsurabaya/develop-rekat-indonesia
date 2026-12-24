package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import lombok.Data;

@Data
public class ServiceSpecificCount {

	private Long serviceId;
	
	private String serviceName;
	
	private Long languageId;
	
	private Long totalResponseCount;
	
	private Long languageSpecificResponseCount;
	
	private List<CaseStatusSpecificCount> caseStatusSpecificCount;

	private List<ChannelSpecificCountForService> channelSpecficCount;

	
}
