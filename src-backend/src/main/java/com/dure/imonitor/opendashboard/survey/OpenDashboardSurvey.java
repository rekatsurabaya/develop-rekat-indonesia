package com.dure.imonitor.opendashboard.survey;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.opendashboard.request.DistrictOptionRequest;
import com.dure.imonitor.opendashboard.request.DistrictSurveyRequest;
import com.dure.imonitor.opendashboard.request.GlobalCountersRequest;
import com.dure.imonitor.opendashboard.request.HealthFacilityOptionRequest;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.request.SurveyRequest;
import com.dure.imonitor.opendashboard.response.CasesOptionResponseDetails;
import com.dure.imonitor.opendashboard.response.DistrictOptionResponse;
import com.dure.imonitor.opendashboard.response.DistrictSurveyResponse;
import com.dure.imonitor.opendashboard.response.HealthFacilityOptionResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetMonthWiseUsersCountRequest;

public interface OpenDashboardSurvey {
	Map<String,Long> getGlobalCounters(GlobalCountersRequest globalCountersRequest, UserDTO userDTO);
	
		Map<String, Map<String, Integer>> getSurveyCategoryMonthWiseChart(GlobalCountersRequest globalCountersRequest, UserDTO userDTO);
	
		Map<String, Integer> getSurveyCategoryDistributionChart(GlobalCountersRequest globalCountersRequest,UserDTO userDTO);
	
		Map<String, Map<String, Integer>> getSurveyCategoryDistributionBasedOnGenderChart(GlobalCountersRequest globalCountersRequest, UserDTO userDTO);
		
		Map<Long, String> getSurveyDetailsBasedOnCategory(GlobalCountersRequest globalCountersRequest,UserDTO userDTO);

		Map<String, Long> getUsersCounters(GlobalCountersRequest globalCountersRequest, UserDTO userDTO);
		
		Map<String, Integer> getMonthWiseOnboardedUsersCount(GetMonthWiseUsersCountRequest getMonthWiseUsersCountRequest);

		List<DistrictSurveyResponse> getSurveyCountDistrictWiseForMap(DistrictSurveyRequest districtSurveyRequest);

		Map<String, Long> getSurveyResponseCountsForDiagnosedUsers(DistrictSurveyRequest districtSurveyRequest);
		
		Map<String, Map<String, Integer>> surveyDependentCountForOpenDashboard(SurveyRequest surveyRequest, UserDTO userDTO);

		List<CasesOptionResponseDetails> surveyCountForOpenDashboard(SurveyRequest surveyRequest, UserDTO userDTO);

		DistrictOptionResponse getDistrictOptions(DistrictOptionRequest districtOptionRequest);

		HealthFacilityOptionResponse getHealthFacilityOptions(HealthFacilityOptionRequest healthFacilityOptionRequest);

		List<Map<String, String>> getWhatsAppUsers(OpenDashboardRequest openDashboardRequest);


}
