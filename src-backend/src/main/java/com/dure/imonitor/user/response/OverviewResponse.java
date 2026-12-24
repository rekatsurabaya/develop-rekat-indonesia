package com.dure.imonitor.user.response;

import java.util.ArrayList;
import java.util.List;

import com.dure.imonitor.cases.request.GetSurveyDashboardUsingCommunityIdRequest;
import com.dure.imonitor.cases.response.GetCaseListForMapResponse;
import com.dure.imonitor.cases.response.GetDashboardStatsForServiceResponse;
import com.dure.imonitor.cases.response.GetServiceInfoForDashboardUsingCommunityIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetServiceCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.GetSurveyCountAnanlysisResponse;
import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;

import lombok.Data;


@Data
public class OverviewResponse {

	private long numberOfUsersWhoRaiseCase;
	private long numberOfApplicants;
	private long numberOfGuestUsers;
	private long numberOfApplicantAndGuestUsers;
	private long numberOfForumChatUsers;
	private List<RegistrationInfoAnalysis> registrationInfoAnalysis;
	private List<ChannelSpecificCount> channelSpecificUserCount;
	List<GetServiceInfoForDashboardUsingCommunityIdResponse>  getServiceInfoForDashboardUsingCommunityIdResponse = new ArrayList<>();
	List<GetSurveyDashboardUsingCommunityIdRequest> responseList = new ArrayList<GetSurveyDashboardUsingCommunityIdRequest>();
	GetSurveyCountAnanlysisResponse getSurveyCountAnanlysisResponse;
	GetServiceCountAnanlysisResponse getServiceCountAnanlysisResponse ;
	GetDashboardStatsForServiceResponse dashboardStatsForServiceResponse;
	List<GetCaseListForMapResponse> caseListForMapResponses;
	 
}
