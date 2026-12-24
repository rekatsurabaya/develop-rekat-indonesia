package com.dure.imonitor.user.pojo;

import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.ServiceInfoFilter;

import lombok.Data;

@Data
public class RoleSpecificFilters {

	List<RegistrationFilter> registationFilter;
	
	private List<ServiceInfoFilter> serviceFilters;
	
	private List<FilterCriteriaBasedOnLocations> locationFilters;
}
