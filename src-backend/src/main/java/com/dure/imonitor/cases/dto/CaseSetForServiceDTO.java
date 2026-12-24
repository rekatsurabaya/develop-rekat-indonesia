package com.dure.imonitor.cases.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseSetForServiceDTO extends BaseDTO{

	private long id;
	private String communityId;
	private Long userId;
	private String socialUID;
	private String serviceType;
	private CommunicationDetails communicationDetails;
	private Long serviceId;
	private String serviceName; 
	private Long languageId;
	private UserDetails userDetails;
	private CaseStatus caseStatus;
	private List<CaseStatus> caseHistory;
	private List<QuestionResponse> questionResponse;
	private LocationDetails locationDetails;
	private Boolean caseReadByAdmin = Boolean.FALSE;
	private String offlineDate;
	private String channelType;
	private List<CommunityCaseCategory> caseCategory;
	private List<CommunityCaseSupport> caseReport;
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	private NearmeDetails nearmeDetails;
	private Long healthWorkerId;
	private String healthWorkerUserName;
	private String serviceInfo;
	private Boolean communityService;
	public CaseSetForServiceDTO(long id, String communityId, Long userId, CommunicationDetails communicationDetails,
			Long serviceId, String serviceName, Long languageId, UserDetails userDetails,CaseStatus caseStatus,
			List<CaseStatus> caseHistory, List<QuestionResponse> questionResponse, LocationDetails locationDetails,
			Boolean caseReadByAdmin, String offlineDate, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy, String channelType,List<CommunityCaseCategory> caseCategory,List<CommunityCaseSupport> caseReport,NearmeCaseIdDetails nearmeCaseIdDetails,
			NearmeDetails nearmeDetails,Long healthWorkerId,String healthWorkerUserName,String serviceInfo,Boolean communityService) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.communicationDetails = communicationDetails;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.languageId = languageId;
		this.userDetails = userDetails;
		this.caseStatus = caseStatus;
		this.caseHistory = caseHistory;
		this.questionResponse = questionResponse;
		this.locationDetails = locationDetails;
		this.caseReadByAdmin = caseReadByAdmin;
		this.offlineDate = offlineDate;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.channelType = channelType;
		this.caseCategory=caseCategory;
		this.caseReport =caseReport;
		this.nearmeCaseIdDetails = nearmeCaseIdDetails;
		this.nearmeDetails = nearmeDetails;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUserName = healthWorkerUserName;
		this.serviceInfo = serviceInfo;
		this.communityService = communityService;
	}
	
	
}
