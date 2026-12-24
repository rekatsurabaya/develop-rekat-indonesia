package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetHybridLocationComponentRequest {
	private String communityId;
	private Long id;
	private String provinceName;
	private String districtName;
}
