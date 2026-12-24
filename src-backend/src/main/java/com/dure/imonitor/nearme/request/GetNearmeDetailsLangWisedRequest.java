package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetNearmeDetailsLangWisedRequest {
	
	private String communityId;
	private long nearmeId;
	private Integer languageId;
}
