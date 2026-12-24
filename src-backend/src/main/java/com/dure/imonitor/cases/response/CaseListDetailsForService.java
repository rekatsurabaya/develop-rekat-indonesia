package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;


@Data
public class CaseListDetailsForService {

	private Long userId;
	private String userName;
	private Long caseId;
	private Long serviceId;
	private String serviceName;
	//@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	private String fcmId;
	private String channel;
	private String snatchbotuser;
	private Boolean caseReadByAdmin;
	private List<Double> coordinates ;
	private Long languageId;
	private Date lastModifiedDate;
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	private NearmeDetails nearmeDetails;
	private Long healthWorkerId;
	private String healthWorkerUsername;
	private Boolean communityService;
	private Boolean isRead;
	private RegistrationInfoList registrationInfoList;
	private String caseIdStatus;
	private String postValidateStatus;
	
	@JsonInclude(Include.NON_NULL)
	private String caseResponderEmail;
	private String feedbackType;

	public CaseListDetailsForService(Long userId, String userName, Long caseId, Long serviceId, String serviceName,
			Date createdDate, String fcmId, String channel, String snatchbotuser, Boolean caseReadByAdmin,
			List<Double> coordinates, Long languageId, Date lastModifiedDate, NearmeCaseIdDetails nearmeCaseIdDetails,
			NearmeDetails nearmeDetails, Long healthWorkerId, String healthWorkerUsername, Boolean communityService,Boolean isRead,
			RegistrationInfoList registrationInfoList,String feedbackType) {
		this.userId = userId;
		this.userName = userName;
		this.caseId = caseId;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.createdDate = createdDate;
		this.fcmId = fcmId;
		this.channel = channel;
		this.snatchbotuser = snatchbotuser;
		this.caseReadByAdmin = caseReadByAdmin;
		this.coordinates = coordinates;
		this.languageId = languageId;
		this.lastModifiedDate = lastModifiedDate;
		this.nearmeCaseIdDetails = nearmeCaseIdDetails;
		this.nearmeDetails = nearmeDetails;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUsername = healthWorkerUsername;
		this.communityService = communityService;
		this.isRead = isRead;
		this.registrationInfoList = registrationInfoList;
		this.feedbackType = feedbackType;

	}
	
	public CaseListDetailsForService(Long serviceId) {
		this.serviceId = serviceId;
	}
	
	public CaseListDetailsForService() {
	}
	
	
}
