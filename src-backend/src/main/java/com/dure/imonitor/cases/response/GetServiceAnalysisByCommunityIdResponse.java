package com.dure.imonitor.cases.response;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetServiceAnalysisByCommunityIdResponse implements Serializable{

	private Long caseId;
	private Long userId;
	private String communityId;
	private String userName;
	private String nickName;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	private Long serviceId;
	private String serviceName;
	private String caseStatus;	
	private List<QuestionResponseAnalysis> questionResponseAnalysis;
	private Long languageId;
	private String channelType;
	private List<CommunityCaseCategory> caseCategory;
	private LocationDetails locationDetails;
	private List<CaseStatus> caseHistory;
	private List<CommunityCaseSupport> caseReport;
	private String networkCode;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;
	private String township;
	private String healthWorkerUsername;
	private CaseStatus completeCaseStatus;
	private Long healthWorkerId;
	
	
}
