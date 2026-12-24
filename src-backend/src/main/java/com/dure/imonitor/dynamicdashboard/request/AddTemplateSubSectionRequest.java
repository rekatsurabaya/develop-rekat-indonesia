package com.dure.imonitor.dynamicdashboard.request;

import java.util.List;

import lombok.Data;

@Data
public class AddTemplateSubSectionRequest {

	private String communityId;
	private Long templateSectionId;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private List<Long> surveySectionIdList;
}
