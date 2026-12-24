package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.CommunityWiseTemplates;

import lombok.Data;

@Data
public class SaveCommunityTemplateRequest {

	private String communityId;

	private List<CommunityWiseTemplates> templateList;
	
	private Boolean isActive;

}

