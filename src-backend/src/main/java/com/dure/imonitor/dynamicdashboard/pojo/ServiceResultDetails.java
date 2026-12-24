package com.dure.imonitor.dynamicdashboard.pojo;

import lombok.Data;

@Data
public class ServiceResultDetails {

	private String communityId;
	private Long serviceId;
	private String serviceName;
	private Long languageId;
	private String colour;
	private Long count;
}
