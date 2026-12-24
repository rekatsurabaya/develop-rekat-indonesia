package com.dure.imonitor.cases.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class AnalyticCaseSetServiceQuestionAnswersDTO {

	private Long id;
	private Long userId;
	private String communityId;
	private Long caseId;
	private Long languageId;
	private String userName;
	private String nickName;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	private Long serviceId;
	private String serviceName;
	private String caseStatus;	
	private List<QuestionResponseAnalysis> questionResponseAnalysis;
	private String channelType;
	private List<CommunityCaseCategory> caseCategory;
	private LocationDetails locationDetails;
	private List<CaseStatus> caseHistory;
	private List<CommunityCaseSupport> caseReport;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;
	private String township;
	private CaseStatus completeCasesattus;
	private Long healthWorkerId;
	
	public AnalyticCaseSetServiceQuestionAnswersDTO(Long id, Long userId,String communityId,Long caseId,Long languageId, String userName, String nickName,Date createdDate,
			Long serviceId, String serviceName, String caseStatus,
			List<QuestionResponseAnalysis> questionResponseAnalysis, String channelType,List<CommunityCaseCategory> caseCategory,
			LocationDetails locationDetails,List<CaseStatus> caseHistory,	 List<CommunityCaseSupport> caseReport,Date lastModifiedDate,String township,Long healthWorkerId) {
		super();
		this.id = id;
		this.userId = userId;
		this.communityId = communityId;
		this.caseId = caseId;
		this.userName = userName;
		this.nickName = nickName;
		this.createdDate = createdDate;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.caseStatus = caseStatus;
		this.questionResponseAnalysis = questionResponseAnalysis;
		this.languageId = languageId;
		this.channelType = channelType;
		this.caseCategory= caseCategory;
		this.locationDetails= locationDetails;
		this.caseHistory= caseHistory;
		this.caseReport = caseReport;
		this.lastModifiedDate = lastModifiedDate;
		this.township = township;
		this.healthWorkerId=healthWorkerId;
	}

	public AnalyticCaseSetServiceQuestionAnswersDTO(Long id, Long userId, String communityId, Long caseId,
			Long languageId, String userName, String nickName, Date createdDate, Long serviceId, String serviceName,
			String caseStatus, List<QuestionResponseAnalysis> questionResponseAnalysis, String channelType,
			List<CommunityCaseCategory> caseCategory, LocationDetails locationDetails, List<CaseStatus> caseHistory,
			List<CommunityCaseSupport> caseReport, Date lastModifiedDate, String township,
			CaseStatus completeCasesattus) {
		super();
		this.id = id;
		this.userId = userId;
		this.communityId = communityId;
		this.caseId = caseId;
		this.languageId = languageId;
		this.userName = userName;
		this.nickName = nickName;
		this.createdDate = createdDate;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.caseStatus = caseStatus;
		this.questionResponseAnalysis = questionResponseAnalysis;
		this.channelType = channelType;
		this.caseCategory = caseCategory;
		this.locationDetails = locationDetails;
		this.caseHistory = caseHistory;
		this.caseReport = caseReport;
		this.lastModifiedDate = lastModifiedDate;
		this.township = township;
		this.completeCasesattus = completeCasesattus;
		
	}
	
	
	
	
}
