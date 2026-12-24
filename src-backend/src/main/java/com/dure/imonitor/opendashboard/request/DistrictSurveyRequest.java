package com.dure.imonitor.opendashboard.request;

import com.dure.imonitor.opendashboard.pojo.GlobalFilter;

import lombok.Data;

@Data
public class DistrictSurveyRequest {
	
	 private String communityId;
	 private GlobalFilter globalFilters;

}
