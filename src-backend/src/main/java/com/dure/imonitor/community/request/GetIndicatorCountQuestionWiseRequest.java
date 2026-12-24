package com.dure.imonitor.community.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.DataSourceFilter;
import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetIndicatorCountQuestionWiseRequest {

	
	private String communityId;
	private Long registrationQuestionId;
	private Map<Integer, String> optionMap; 
	private FilterCriteriaBasedOnLocations locationFilters; 
	private Boolean gpsFlag;
	private DateFilter dateFilter;
	private Boolean isParentCheck;
	private Boolean userCollectionCheck = Boolean.FALSE;
	private List<Long> nearmeFilters;
	private DataSourceFilter dataSourceFilter;
	private List<Long> serviceIds;
	/** When set, match cases whose projectIds intersect */
	private List<Long> projectIds;
	private List<String> caseStatusFilter;
	private Map<String,List<String>> topIndicator;
	private Boolean assistedModelFlag;
	private Boolean isIndexUser;
}
