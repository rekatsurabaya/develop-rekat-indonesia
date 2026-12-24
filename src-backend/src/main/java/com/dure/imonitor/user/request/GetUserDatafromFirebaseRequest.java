package com.dure.imonitor.user.request;

import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetUserDatafromFirebaseRequest {
	
	private String communityId;
	private DateFilter dateFilter;

}
