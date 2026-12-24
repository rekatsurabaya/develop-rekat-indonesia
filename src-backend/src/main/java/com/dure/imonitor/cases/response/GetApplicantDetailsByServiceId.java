package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class GetApplicantDetailsByServiceId {
	
	private Long serviceId;
	private String serviceName;
	private Long caseId;
	private Long userId;
	private String userName;
	private String userType;
	private Long roleId;
	private String roleType;
	private String serialNumber;
	private String fcmId;
	private String country;
	private Profile profile;
	private LocationDetails locationDetails;
	private List<QuestionResponseAnalysis> registrationDetails;
	private List<QuestionResponseAnalysis> caseResponse;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date onboardingDate;

}
