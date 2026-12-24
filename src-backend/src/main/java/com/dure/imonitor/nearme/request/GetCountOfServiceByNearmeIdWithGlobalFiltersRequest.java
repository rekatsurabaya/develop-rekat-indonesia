package com.dure.imonitor.nearme.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetCountOfServiceByNearmeIdWithGlobalFiltersRequest {
	private Long id;
	
	private GlobalFilters globalFilters;
}
