package com.dure.imonitor.cases.request;
import java.util.List;

import com.dure.imonitor.master.model.MasterCaseStatus;

import lombok.Data;
@Data
public class AddCaseStatusForCommunityRequest {
	
	private Long id;
	
	private String communityId;
	
	private List<MasterCaseStatus> caseStatus;
	
	private Boolean CaseStatusFeedback = Boolean.TRUE;
	
	private Boolean isActive = Boolean.TRUE;

}
