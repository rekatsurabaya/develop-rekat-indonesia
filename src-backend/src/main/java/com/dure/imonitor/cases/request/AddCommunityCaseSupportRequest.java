package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseSupport;

import lombok.Data;

@Data
public class AddCommunityCaseSupportRequest {

	private String communityId;
	private Long caseId;
	private List<CommunityCaseSupport> communityCaseSupport;
	
}
