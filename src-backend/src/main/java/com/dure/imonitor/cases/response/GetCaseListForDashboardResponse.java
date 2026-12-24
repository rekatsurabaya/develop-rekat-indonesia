package com.dure.imonitor.cases.response;



import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class GetCaseListForDashboardResponse {

	private Long userId;
	private String userName;
	private Long caseId;
	private Long serviceId;
	private String serviceName;
	private List<Double> coordinates ;
	private List<CommunityCaseCategory> caseCategory;
	private List<CommunityCaseSupport> caseReport;
	private String caseStatus;
	private String gender;
	private String keyPopulation;
	private Long languageId;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	private NearmeCaseIdDetails nearmeCaseIdDetails;
}
