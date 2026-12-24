package com.dure.imonitor.master.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class GetMasterISOCountryListRequest {
	
	@NotNull
	private String communityId;
	
	
}
