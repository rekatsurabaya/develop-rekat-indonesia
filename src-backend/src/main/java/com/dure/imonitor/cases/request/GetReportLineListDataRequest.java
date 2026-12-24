package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetReportLineListDataRequest {
	
	private String communityId;
	
	private Long languageId;
	
	private Boolean loadAllData = false;
	
	private Integer limitFrom;
	
	private Integer limitTo;
	
	private Long roleId;
	
	private GlobalFilters globalFilters;
	
	private Boolean isDefaultFilters = Boolean.TRUE;
	
	private Boolean limitToApply = false;
	
	
	
    
    
    

}
