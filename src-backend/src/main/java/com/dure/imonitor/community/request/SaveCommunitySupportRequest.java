package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseSupport;

import lombok.Data;

@Data
public class SaveCommunitySupportRequest {

	private String communityId;
	
	private List<CommunityCaseSupport> supportList;
}
