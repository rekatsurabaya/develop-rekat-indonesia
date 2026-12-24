package com.dure.imonitor.nearme.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest {
	
	private String communityId;
	private Long serviceId;
	private Long questionId;
	private GlobalFilters globalFilters;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId;

}
