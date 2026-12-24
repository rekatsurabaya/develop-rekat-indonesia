package com.dure.imonitor.cases.service;

import java.util.List;

import com.dure.imonitor.cases.request.AddWorkflowCommunityCaseStatusRequest;
import com.dure.imonitor.cases.request.GetCaseStatusForCommunityRequest;
import com.dure.imonitor.cases.request.GetWorkflowCommunityCaseStatusRequest;
import com.dure.imonitor.cases.request.LinkCaseStatusToCommunityRequest;
import com.dure.imonitor.cases.response.GetCaseStatusForCommunityResponse;
import com.dure.imonitor.cases.response.GetWorkflowCommunityCaseStatusResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface CaseStatusService {
	
	String linkCaseStatusToCommunity(LinkCaseStatusToCommunityRequest linkCaseStatusToCommunityRequest , UserDTO userDTO);
	
	String addWorkflowCommunityCaseStatus(AddWorkflowCommunityCaseStatusRequest addWorkflowCommunityCaseStatusRequest , UserDTO userDTO);

	List<GetCaseStatusForCommunityResponse> getCaseStatusForCommunity(GetCaseStatusForCommunityRequest getCaseStatusForCommunityRequest, UserDTO userDTO);
	
	GetWorkflowCommunityCaseStatusResponse getWorkflowCommunityCaseStatus(GetWorkflowCommunityCaseStatusRequest getWorkflowCommunityCaseStatusRequest, UserDTO userDTO);
	
}
