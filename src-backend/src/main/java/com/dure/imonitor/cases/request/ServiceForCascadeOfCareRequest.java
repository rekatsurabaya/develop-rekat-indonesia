package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class ServiceForCascadeOfCareRequest {
	private String communityId;
	private Long selectedLanguageId;
	private Integer limitFrom;
	private Integer limitTo;
	private Boolean limitFlag = Boolean.FALSE;
	private GlobalFilters globalFilters;
	private Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
}
