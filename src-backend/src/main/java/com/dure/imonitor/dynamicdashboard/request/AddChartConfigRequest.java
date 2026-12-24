package com.dure.imonitor.dynamicdashboard.request;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.pojo.AxisDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SurveyDetails;

import lombok.Data;

@Data
public class AddChartConfigRequest {

	private String communityId;
	private Long templateSectionId;
	private Long templateSubSectionId;
	private Long languageId;
	private Long componentId;
	private Long chartId;
	private Long operationsId;
	private String name;
	private String description;
	private String colour;
	private List<AxisDetails> axisDetailsList;
	private List<ServiceDetails> serviceDetailsList;
	private List<SurveyDetails> surveyDetailsList;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private List<Long> surveySectionIdList;
	private List<Integer> caseStatusIdList;
	private List<Long> submissionTypeIdList;
}
