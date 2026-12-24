package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetNearmeWiseCasesCountRequest {
	
	private String communityId;
	private Integer limitFrom;
	private Integer limitTo;
	private Boolean loadAllData = Boolean.TRUE;
	
}
