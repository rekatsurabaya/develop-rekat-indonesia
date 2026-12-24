package com.dure.imonitor.nearme.request;

import java.util.List;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetNearmeWiseCasesCountWithGlobalFiltersRequest {
	
	private String communityId;
	
	private GlobalFilters globalFilters;

	/**
	 * Top-level Project filter (CLM style). Merged into globalFilters.projectIds when present.
	 * Omit / empty = All projects.
	 */
	private List<Long> projectIds;
	
	private Boolean isDefaultFilters = Boolean.TRUE;
	
    private Long roleId;
    
    private Boolean loadAllData = true;
    
	private Integer limitFrom;
	
	private Integer limitTo;

}
