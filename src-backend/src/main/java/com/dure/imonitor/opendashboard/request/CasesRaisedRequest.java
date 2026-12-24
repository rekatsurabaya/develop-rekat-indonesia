package com.dure.imonitor.opendashboard.request;

import java.util.List;

import lombok.Data;

@Data
public class CasesRaisedRequest {
	private String communityId;
	private Long serviceId;
	private List<String> caseStatusFilter;
	private String identifier;
}
