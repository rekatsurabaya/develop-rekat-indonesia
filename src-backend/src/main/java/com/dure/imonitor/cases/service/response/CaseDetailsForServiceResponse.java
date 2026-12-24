package com.dure.imonitor.cases.service.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.model.ResponderCaseIdLinking;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;
import net.sf.json.JSONObject;

@Data

public class CaseDetailsForServiceResponse {

	private Long id;
	private String communityId;
	private Long userId;
	private String fcmId;
	private CommunicationDetails communicationDetails;
	private Long serviceId;
	private String serviceName;
	private Long languageId;
	private UserDetails userDetails;
	private CaseStatus caseStatus;
	private List<CaseStatus> caseHistory;
	private List<QuestionResponse> questionResponse;
	private List<CommunityCaseCategory> categoryList;
	private List<CommunityCaseSupport> supportList;
	private LocationDetails locationDetails;
	private Boolean caseReadByAdmin = Boolean.FALSE;
	private List<JSONObject> userRegistrationResponseList;
	private String offlineDate;
	private Date createdDate;
	private Date lastModifiedDate;
	private ResponderCaseIdLinking responderCaseIdLinking;
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	private NearmeDetails nearmeDetails;
	private Long healthWorkerId;
	private String healthWorkerUsername;
	private String nickName;
	
	@JsonInclude(Include.NON_NULL)
	private String caseResponderEmail;
	
	private String postValidateStatus;

	public CaseDetailsForServiceResponse(Long id, String communityId, Long userId, String fcmId,
			CommunicationDetails communicationDetails, Long serviceId, String serviceName, Long languageId,
			UserDetails userDetails, CaseStatus caseStatus, List<CaseStatus> caseHistory,
			List<QuestionResponse> questionResponse, List<CommunityCaseCategory> categoryList,
			List<CommunityCaseSupport> supportList, LocationDetails locationDetails, Boolean caseReadByAdmin,List<JSONObject> userRegistrationResponseList,
			String offlineDate, Date createdDate,Date lastModifiedDate,ResponderCaseIdLinking responderCaseIdLinking,NearmeCaseIdDetails nearmeCaseIdDetails,
			NearmeDetails nearmeDetails,Long healthWorkerId,String healthWorkerUsername,String nickName,String caseResponderEmail) {

		super();
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.fcmId = fcmId;
		this.communicationDetails = communicationDetails;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.languageId = languageId;
		this.userDetails = userDetails;
		this.caseStatus = caseStatus;
		this.caseHistory = caseHistory;
		this.questionResponse = questionResponse;
		this.categoryList = categoryList;
		this.supportList = supportList;
		this.locationDetails = locationDetails;
		this.caseReadByAdmin = caseReadByAdmin;
		this.userRegistrationResponseList = userRegistrationResponseList;
		this.offlineDate = offlineDate;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.responderCaseIdLinking = responderCaseIdLinking;
		this.nearmeCaseIdDetails = nearmeCaseIdDetails;
		this.nearmeDetails = nearmeDetails;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUsername = healthWorkerUsername;
		this.nickName = nickName;
		this.caseResponderEmail= caseResponderEmail;
	}
	
}