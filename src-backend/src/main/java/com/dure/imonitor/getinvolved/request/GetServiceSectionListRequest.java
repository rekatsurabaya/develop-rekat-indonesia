package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetServiceSectionListRequest {
	private String communityId;
	private Long serviceId;
	private Long sectionId;
}
