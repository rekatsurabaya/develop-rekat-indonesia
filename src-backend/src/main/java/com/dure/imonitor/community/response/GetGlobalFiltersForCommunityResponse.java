package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.pojo.ServiceFilters;
import com.dure.imonitor.community.pojo.SurveyFilters;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.nearme.response.GetNearmeByCommunityIdResponse;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class GetGlobalFiltersForCommunityResponse {
	
	private List<GetRegistrationQuestionsResponse> registrationQuestionsFilters;
	
	private List<ServiceFilters> serviceFilters;
	
	private List<SurveyFilters> surveyFilters;
	
	private List<GetNearmeByCommunityIdResponse> nearmeFilters;
	
	private JSONArray locationFilters;
	
	private Long languageId;

}
