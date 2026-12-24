package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import lombok.Data;

@Data
public class ChannelSpecificCountForService {

	private String channelType;
	private String channelShortName;
	private String channelName;
	private Long channelCount;
	private List<CaseStatusSpecificCount> caseStatusSpecificCount;

}
