package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class DownloadCasePdfReportByFacilityIdRequest {
	private String communityId;
	private Long nearmeId;
	private String nearmeName;
	private Integer languageId;

	private Long roleId;
	
	private GlobalFilters globalFilters;
	
	private Boolean isDefaultFilters = Boolean.TRUE;
}
