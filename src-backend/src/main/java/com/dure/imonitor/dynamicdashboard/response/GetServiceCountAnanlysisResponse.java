package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data	
@AllArgsConstructor
public class GetServiceCountAnanlysisResponse{

	private String communityId;
	
	private Long totalResponseCountByCommunityId;
	
	private Long totalResponseCountByLanguageId;
	
	private List<ServiceSpecificCount> serviceCount;
}
