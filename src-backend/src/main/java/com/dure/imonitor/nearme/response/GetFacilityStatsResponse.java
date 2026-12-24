package com.dure.imonitor.nearme.response;

import java.util.List;

import com.dure.imonitor.nearme.pojo.SubFacility;

import lombok.Data;

@Data
public class GetFacilityStatsResponse {
	
	private Integer facilityCount;
	
	private List<SubFacility> subFacility;
	

}
