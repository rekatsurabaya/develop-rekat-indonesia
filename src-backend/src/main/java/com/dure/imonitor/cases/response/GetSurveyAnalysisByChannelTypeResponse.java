package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.model.ChannelCount;

import lombok.Data;

@Data
public class GetSurveyAnalysisByChannelTypeResponse {

	private List<ChannelCount> channelCount;
	private Integer totalCount;
	
}
