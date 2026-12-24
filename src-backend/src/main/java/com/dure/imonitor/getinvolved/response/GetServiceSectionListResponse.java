package com.dure.imonitor.getinvolved.response;

import java.util.List;

import com.dure.imonitor.getinvolved.model.ServiceSection;

import lombok.Data;

@Data
public class GetServiceSectionListResponse {
	private String communityId;
	private Long serviceId;
	private List<ServiceSection> serviceSectionList;
}
