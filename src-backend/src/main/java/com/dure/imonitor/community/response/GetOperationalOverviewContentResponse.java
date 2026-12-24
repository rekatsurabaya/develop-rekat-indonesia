package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.response.GetServiceCountAnanlysisResponse;
import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;
import com.dure.imonitor.user.response.ChannelSpecificCount;

import lombok.Data;

@Data
public class GetOperationalOverviewContentResponse {
	
	private long numberOfUsersWhoRaiseCase;
	private long numberOfApplicants;
	private long numberOfGuestUsers;
	private long numberOfApplicantAndGuestUsers;
	private long numberOfForumChatUsers;
	private List<RegistrationInfoAnalysis> registrationInfoAnalysis;
	private List<ChannelSpecificCount> channelSpecificUserCount;
	GetServiceCountAnanlysisResponse getServiceCountAnanlysisResponse ;

}
