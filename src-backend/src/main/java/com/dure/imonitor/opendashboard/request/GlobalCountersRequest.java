package com.dure.imonitor.opendashboard.request;

import com.dure.imonitor.opendashboard.pojo.GlobalFilter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GlobalCountersRequest {
	private String communityId;
	private GlobalFilter globalFilters;
	private String categoryName;

}
