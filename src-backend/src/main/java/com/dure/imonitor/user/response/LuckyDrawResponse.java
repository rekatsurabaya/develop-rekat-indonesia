package com.dure.imonitor.user.response;

import java.util.List;

import lombok.Data;

@Data
public class LuckyDrawResponse {

	
	private String communityId;
	private List<Long>luckyDrawUsers;
	
	public LuckyDrawResponse(String string) {
	}
}
