package com.dure.imonitor.dynamicdashboard.response;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.pojo.AxisDetails;
import com.dure.imonitor.dynamicdashboard.pojo.CaseStatusResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.OptionMapResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SubmissionTypeResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SurveyResultDetails;

import lombok.Data;

@Data
public class GetChartConfigResponse {

	private Long id;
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
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private List<Long> surveySectionIdList;
	private List<OptionMapResultDetails> optionMapResultDetails;
	private List<CaseStatusResultDetails> caseStatusResultDetails;
	private List<SubmissionTypeResultDetails> submissionTypeResultDetails;
	private List<ServiceResultDetails> serviceResultDetails;
	private List<SurveyResultDetails> surveyResultDetails;
	private Long totalCount;
	private Long sequenceId;
}
