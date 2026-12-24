package com.dure.imonitor.dynamicdashboard.request;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.pojo.TemplateDetails;

import lombok.Data;

@Data
public class LinkTemplateToCommunityRequest {

	private String communityId;
	List<TemplateDetails> templateDetailsList;
}
