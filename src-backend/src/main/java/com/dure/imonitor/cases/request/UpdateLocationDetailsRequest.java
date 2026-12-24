package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.LocationDetailsData;

import lombok.Data;

@Data
public class UpdateLocationDetailsRequest {
	
	private String communityId;
	
	private List<LocationDetailsData> locationData;

}
