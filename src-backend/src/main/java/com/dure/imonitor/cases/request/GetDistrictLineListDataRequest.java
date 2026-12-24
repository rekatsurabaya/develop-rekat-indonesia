package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetDistrictLineListDataRequest {
	
	private String communityId;
	
	private Long roleId;
	
	private GlobalFilters globalFilters;
	
	private Boolean isDefaultFilters = Boolean.TRUE;

}
