package com.dure.imonitor.cases.request;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.community.pojo.DataSourceFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetCaseListForServiceRequest {

	private String communityId;
	private Long languageId;
	private Long selectedLanguage;
	private Long userId;
	private String socialUID;
	private List<FilterCriteriaBasedOnRegistration> filterList;
    private FilterCriteriaBasedOnLocations locationWiseFilterList;
    private Boolean locationFlag = Boolean.FALSE;   // myrights specific development.
    private Boolean networkFlag = Boolean.FALSE; // myrights specific development.
    private Boolean communityService = Boolean.FALSE ; // peru specific development.
    private Boolean loadAllData = Boolean.TRUE ; 
    private String caseStatus;
    private Boolean limitDataFlag = Boolean.FALSE; 
    private Integer limitFrom; 
    private Integer limitTo; 
    private List<String> caseStatusList;
    
    private Long searchUserId;
    private Long searchCaseId;
    private String searchCaseName;
    private Long searchServiceId;
    private GlobalFilters globalFilters;
    private DataSourceFilter dataSourceFilter;
    private Date from;
    private Date to ;
    
    
    
    
}
