package com.dure.imonitor.master.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class GetMasterISOProvinceListRequest {
	@NotNull
	private String communityId;
	@NotNull
	private String countryName;
}
