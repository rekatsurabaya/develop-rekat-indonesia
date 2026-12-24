package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.pojo.GetTemplateSubSectionDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetTemplateSectionDetailsByTemplateIdResponse {

	private Long id;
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
	private Long sequenceId;
	private List<GetTemplateSubSectionDetails> templateSubSectionDetails;
	private List<GetChartConfigResponse> chartConfigDetails;
}
