package com.dure.imonitor.user.response;

import lombok.Data;

@Data
public class ChannelSpecificCount {

	private String channelType;
	private String channelShortName;
	private String channelName;
	private Long channelCount;
}
