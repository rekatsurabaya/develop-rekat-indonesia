package com.dure.imonitor.user.model;

import lombok.Data;

@Data
public class ChannelCountForUser {
	
	private Long channelId;
	private String channelName;
	private Integer count;
	
	public ChannelCountForUser(Long id, String channelName2, int i) {
		// TODO Auto-generated constructor stub
	}
}
