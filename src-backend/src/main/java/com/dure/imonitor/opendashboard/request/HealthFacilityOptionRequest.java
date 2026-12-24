package com.dure.imonitor.opendashboard.request;

import java.util.List;

import lombok.Data;
@Data
public class HealthFacilityOptionRequest {
	private List<Long> questionIds;
	private List<String> selectedOptions;
	private Long languageId;
	private String communityId;

}
