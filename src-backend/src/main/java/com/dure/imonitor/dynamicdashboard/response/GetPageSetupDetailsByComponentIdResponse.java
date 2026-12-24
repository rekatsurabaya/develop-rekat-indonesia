package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.pojo.FilterList;
import com.dure.imonitor.dynamicdashboard.pojo.HeaderParameters;

import lombok.Data;

@Data
public class GetPageSetupDetailsByComponentIdResponse {

	private String communityId;
	private Long componentId;
	private FilterList filterList;
	private List<HeaderParameters> headerParameters;
}
