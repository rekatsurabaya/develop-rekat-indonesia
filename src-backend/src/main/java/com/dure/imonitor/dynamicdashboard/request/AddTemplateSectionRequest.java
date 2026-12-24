package com.dure.imonitor.dynamicdashboard.request;

import java.util.List;

import lombok.Data;

@Data
public class AddTemplateSectionRequest {

	private String communityId;
	private Long templateId;
	private Long languageId;
	private Long componentId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private List<Long> surveySectionIdList;
}
