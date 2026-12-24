package com.dure.imonitor.opendashboard.service;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.opendashboard.model.SubCountyOptionResponse;
import com.dure.imonitor.opendashboard.request.CasesCountDetails;
import com.dure.imonitor.opendashboard.request.CasesRaisedRequest;
import com.dure.imonitor.opendashboard.request.CountyOptionRequest;
import com.dure.imonitor.opendashboard.request.HumanRightsCasesRequest;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.request.StatusRequest;
import com.dure.imonitor.opendashboard.request.SubCountyOptionRequest;
import com.dure.imonitor.opendashboard.response.CasesOptionResponseDetails;
import com.dure.imonitor.opendashboard.response.CountyOptionResponse;
import com.dure.imonitor.opendashboard.response.GetCasesCountByServicesResponse;
import com.dure.imonitor.opendashboard.response.GetCasesCountByStatusResponse;
import com.dure.imonitor.opendashboard.response.GetCasesReportedOverTimeResponse;
import com.dure.imonitor.opendashboard.response.StatusResponseResult;
import com.dure.imonitor.user.dto.UserDTO;

public interface OpenDashboardService  {

	GetCasesCountByStatusResponse getCasesCountByStatus(
			OpenDashboardRequest openDashboardRequest,UserDTO userDTO);

	GetCasesCountByServicesResponse getCasesCountByServices(OpenDashboardRequest openDashboardRequest, UserDTO userDTO);

	GetCasesReportedOverTimeResponse getCasesReportedOverTime(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO);
	
	Map<String,Map<String,Long>> getServiceWiseStatusCounter(
			OpenDashboardRequest openDashboardRequest,UserDTO userDTO) ;
	
	
	Map<String,Long> countiesOrUserTypeReportingCases(
			OpenDashboardRequest openDashboardRequest,UserDTO userDTO) ;

	Map<String, Long> distributionOfHumanRights(OpenDashboardRequest openDashboardRequest, UserDTO userDTO);

	List<Map<String,Map<String,Long>>> distributionOfHumanRightsIssues(OpenDashboardRequest openDashboardRequest, UserDTO userDTO);

	List<Map<String, Map<String, Long>>> casesReportedUnderCommodities(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO);

	Map<String,Map<String, Long>> consumablesReportedAsStockOut(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO);

	SubCountyOptionResponse getSubCountyOptions(SubCountyOptionRequest subCountyOptionRequest);

	CountyOptionResponse getCountyOptions(CountyOptionRequest CountyOptionRequest);


	List<CasesOptionResponseDetails> casesCountForOpenDashboard(CasesRaisedRequest casesRaisedRequest, UserDTO userDTO) throws ParseException;

	List<CasesCountDetails> casesCountBasedOnStatus(CasesRaisedRequest casesRaisedRequest, UserDTO userDTO) throws ParseException;
	
	Map<String,Map<String,Long>> casesReportedUnderHumanRights(HumanRightsCasesRequest humanRightsCasesRequest,
			UserDTO userDTO);



	Map<String,Long> getAssistedAndNormalUserCaseCounts(
			OpenDashboardRequest openDashboardRequest);	
	
	Map<String,Map<String,Integer>> getCasesByThematicArea(OpenDashboardRequest openDashboardRequest);

	Map<String , Map<String, Map<String, Integer>>> getTableData(OpenDashboardRequest openDashboardRequest);

	Map<String, Map<String, Map<String, Integer>>> getTBStackedBarChartData(OpenDashboardRequest openDashboardRequest);

	Map<String, Map<String, Map<String, Map<String, Integer>>>> getMalariaLineChart(
			OpenDashboardRequest openDashboardRequest);

	Map<String, Object> getWordCloudDataByCategory(OpenDashboardRequest openDashboardRequest);

	StatusResponseResult getStatusResponseCounters(StatusRequest request);

	Map<String, Long> serviceCaseCounter(StatusRequest request);
	
	

}
