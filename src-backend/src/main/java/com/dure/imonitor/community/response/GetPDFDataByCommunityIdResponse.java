package com.dure.imonitor.community.response;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonInclude(Include.NON_NULL)
@AllArgsConstructor
@NoArgsConstructor
public class GetPDFDataByCommunityIdResponse {
	
	OverviewResponseWithGlobalFilters overviewStats;
	
	OverviewResponseWithGlobalFilters overviewStatsForCurrentMonth;
	
	Map<String,Map<String,Integer>> serviceWiseLineChart;

	Map<String,Long> updatedContentAndTBFacility;
	
	Map<String,String> communityDetails;
	
	List<Map<String,String>> partnersDetails;
	
	Map<String,Map<String,Integer>> genderVsUserTypeChart;
	
	Map<String,Integer> tptIdentified;
	Map<String,Integer> tptIdentifiedForMonth;
	
	Map<String,Map<String,Integer>> socialIndicators;
	
	Map<String,Map<String,Set<Long>>> socialIndicatorsCaseList;
	
	Map<String,Map<String,List<String>>> socialIndicatorsDistrictList;
	
	Map<String,Map<String,List<String>>> socialIndicatorsFacilityList;
	
	Object getPDFDataByCommunityIdData;
	
}
