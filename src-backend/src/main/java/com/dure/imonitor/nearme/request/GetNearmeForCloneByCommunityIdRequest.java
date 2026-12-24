package com.dure.imonitor.nearme.request;

import java.util.List;

import lombok.Data;

@Data
public class GetNearmeForCloneByCommunityIdRequest {

	private String communityId;
	private String countryName;
	private List<String> stateName;
	private List<String> districtName;
	private List<String> cityName;
	private List<String> types;
	
}
