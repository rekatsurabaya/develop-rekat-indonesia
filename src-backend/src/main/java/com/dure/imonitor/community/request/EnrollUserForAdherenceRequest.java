package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;

import lombok.Data;

@Data
public class EnrollUserForAdherenceRequest {

	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	
	private String relation;
	
	private Long childUserId;
	
	private Boolean isSelfEnrollment = Boolean.TRUE;
	
	private String phoneNumber;
	 
	private String channel;	

	private DeviceDetails deviceDetails;

	private List<RegistrationInfo> questionList;

	private Long languageId;
	
}
