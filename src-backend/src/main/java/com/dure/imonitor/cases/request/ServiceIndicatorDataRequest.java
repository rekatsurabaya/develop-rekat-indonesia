package com.dure.imonitor.cases.request;

import java.util.List;

import lombok.Data;

@Data
public class ServiceIndicatorDataRequest {
	private String communityId;
	private List<Long> serviceIds;
	private Long languageId;
}
