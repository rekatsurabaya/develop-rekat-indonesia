package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import com.dure.imonitor.user.response.ChannelSpecificCount;

import lombok.Data;

@Data
public class SurveySpecificCount {

	private Long surveyId;
	
	private String surveyName;
	
	private Long languageId;
	
	private Long totalResponseCount;

	private Long languageSpecificResponseCount;
	
	private List<ChannelSpecificCount> channelSpecficCount;

}
