package com.dure.imonitor.community.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetOverviewContentWithGlobalFiltersRequest {
	
	private String communityId;
	private Integer languageId;
	private GlobalFilters globalFilters;
	private String roleType;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId;
    private Boolean forNewDesignMonthWise= Boolean.FALSE;
}
