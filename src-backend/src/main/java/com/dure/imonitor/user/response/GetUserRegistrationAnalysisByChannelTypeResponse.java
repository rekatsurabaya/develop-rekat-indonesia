package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.model.ChannelCountForUser;

import lombok.Data;

@Data
public class GetUserRegistrationAnalysisByChannelTypeResponse {

	private List<ChannelCountForUser> channelCount;
}
