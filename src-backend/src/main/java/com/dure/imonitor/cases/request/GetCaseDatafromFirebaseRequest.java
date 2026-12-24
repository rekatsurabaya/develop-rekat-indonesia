package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetCaseDatafromFirebaseRequest {
	
	private String communityId;
	private DateFilter dateFilter;
	

}
