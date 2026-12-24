package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;

import lombok.Data;


@Data
public class GetUserCountForDashboardResponse {

	private Integer numberOfUsersWhoRaiseCase;
	private Integer numberOfApplicants;
	private Integer numberOfGuestUsers;
	private Integer numberOfApplicantAndGuestUsers;
	private Integer numberOfForumChatUsers;
	private List<RegistrationInfoAnalysis> registrationInfoAnalysis;
	private List<ChannelSpecificCount> channelSpecificUserCount;
	
}
