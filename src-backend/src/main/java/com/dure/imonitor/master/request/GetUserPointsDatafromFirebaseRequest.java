package com.dure.imonitor.master.request;

import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetUserPointsDatafromFirebaseRequest {

	private String communityId;
	private DateFilter dateFilter;
}
