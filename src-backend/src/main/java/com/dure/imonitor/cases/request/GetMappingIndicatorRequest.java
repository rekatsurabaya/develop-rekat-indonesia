package com.dure.imonitor.cases.request;

import com.mongodb.lang.Nullable;

import lombok.Data;

@Data
public class GetMappingIndicatorRequest {
	
	@Nullable
	private String communityId;

}
