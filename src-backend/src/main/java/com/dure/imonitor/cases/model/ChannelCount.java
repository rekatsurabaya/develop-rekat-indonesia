package com.dure.imonitor.cases.model;

import lombok.Data;

@Data
public class ChannelCount {

	private Long channelId;
	private String channelName;
	private Integer count;
	private Integer responseCount;
}
