package com.dure.imonitor.cases.request;


import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddCaseForServiceRequest extends BaseDTO{

	private long id;
	
	private Long caseId;
	
	@NotNull
	private String communityId;
	
	@NotNull
	private Long userId;
	
	private String socialUID;
	
	private String serviceType;
	
	@NotNull
	private Long serviceId;
	
	private String serviceName;
			
	private CommunicationDetails communicationDetails;
	
	private Long languageId;
	
	private UserDetails userDetails;
	
	private CaseStatus caseStatus;
	
	private String roleType;
	
	private String email;
	
	private List<QuestionResponse> questionResponse;
	
	private String caseIdStatus;
	
	private String offlineDate;
	
	@Transient
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date reqCreatedDate;
	
	@Transient
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date reqLastModifiedDate; 
	
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	
	private NearmeDetails nearmeDetails;
	
	private Long healthWorkerId;
	
	private String healthWorkerUsername;
	
	private String serviceInfo;
	
	private Boolean communityService = Boolean.FALSE;
	
	private String dataSourceId;
	
	private String currentAppVersion;
	
	private String feedbackType;


	
	
}
