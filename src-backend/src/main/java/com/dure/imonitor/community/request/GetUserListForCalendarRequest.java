package com.dure.imonitor.community.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetUserListForCalendarRequest {

	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	
	private Integer page = Constants.PAGENUMBER;
	
	private Integer size = Constants.PAGESIZE;
}
