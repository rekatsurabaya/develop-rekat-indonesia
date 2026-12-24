package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.response.GetChartConfigResponse;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetTemplateSubSectionDetails {

	private Long id;
	private Long templateSectionId;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private List<Long> surveySectionIdList;
	private Long sequenceId;
	private List<GetChartConfigResponse> chartConfigDetails;
}
