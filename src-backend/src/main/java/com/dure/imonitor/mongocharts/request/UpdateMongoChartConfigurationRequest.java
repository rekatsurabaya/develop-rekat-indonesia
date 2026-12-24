package com.dure.imonitor.mongocharts.request;

import java.util.List;

import com.dure.imonitor.mongocharts.pojo.ChartsConfiguration;

import lombok.Data;

@Data
public class UpdateMongoChartConfigurationRequest {

	private long id;
	private String communityId;
	private String baseUrl;
	private List<ChartsConfiguration> mongoChartsList;
}
