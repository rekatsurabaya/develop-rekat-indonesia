package com.dure.imonitor.cms.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetKnowledgableStatsResponse {
	
	private Integer totalContent;
	
	private Long lastWeekContent;
	
	private Integer totalCmsUsers;
	
	private Integer totalUsers;

}
