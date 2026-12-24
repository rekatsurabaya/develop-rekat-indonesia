package com.dure.imonitor.user.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.HealthWorkerDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;




@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetApplicantByFilterResponse {
	
	private Long userId;
    private String userName;
    private String roleType;
    private String userType;
    private Profile profile;
    private LocationDetails locationDetails;
    
    @JsonFormat(pattern = "dd-MMM-yyyy HH:mm:ss")
    private Date onboardingDate;
    
    private RegistrationInfoList registrationInfoList;
    
    private Integer noOfIssuesRaised;
   
   
    
    private CommunicationDetails communicationDetails;
    
    @JsonFormat(pattern = "dd-MMM-yyyy HH:mm:ss")
    private Date lastIssueReportingDate;
    
    private String phoneNumber;
    
    private Boolean isActive; //added for CIHR
    
    private Integer noOfSurveyRaised; //added for CIHR
    
    private Date lastSurveyReportingDate; //added for CIHR
    
    private Long reminderSurveyRaisedCount; //added for CIHR
    
    private Long fortnightlyReminders;   //added for CIHR
    
    private HealthWorkerDetails healthWorkerDetails;
    
    private List<String> issuesReported;
    
    private Long healthWorkerId;
    
    private String healthWorkerUserName;
    
    private String serialNumber;
    
    private Long indexUserId;
    
    private boolean isIndexUser ;
    
    
    
    public GetApplicantByFilterResponse(Long userId, String userName, String roleType, String userType, Profile profile,
			LocationDetails locationDetails, Date onboardingDate, RegistrationInfoList registrationInfoList,
			Integer noOfIssuesRaised, CommunicationDetails communicationDetails, Date lastIssueReportingDate,
			String phoneNumber,HealthWorkerDetails healthWorkerDetails,String serialNumber,Long indexUserId,boolean isIndexUser) {
		super();
		this.userId = userId;
		this.userName = userName;
		this.roleType = roleType;
		this.userType = userType;
		this.profile = profile;
		this.locationDetails = locationDetails;
		this.onboardingDate = onboardingDate;
		this.registrationInfoList = registrationInfoList;
		this.noOfIssuesRaised = noOfIssuesRaised;
		this.communicationDetails = communicationDetails;
		this.lastIssueReportingDate = lastIssueReportingDate;
		this.phoneNumber = phoneNumber;
		this.healthWorkerDetails = healthWorkerDetails;
		this.serialNumber = serialNumber;
		this.indexUserId = indexUserId;
		this.isIndexUser = isIndexUser;
	}
    public GetApplicantByFilterResponse(Long userId, String userName, String roleType, String userType, Profile profile,
            LocationDetails locationDetails, Date onboardingDate, RegistrationInfoList registrationInfoList,
            Integer noOfIssuesRaised, CommunicationDetails communicationDetails, Date lastIssueReportingDate,
            String phoneNumber, HealthWorkerDetails healthWorkerDetails, Long healthWorkerId, String healthWorkerUserName,String serialNumber,Long indexUserId,boolean isIndexUser) {
        this(userId, userName, roleType, userType, profile, locationDetails, onboardingDate, registrationInfoList,
            noOfIssuesRaised, communicationDetails, lastIssueReportingDate, phoneNumber, healthWorkerDetails,serialNumber,indexUserId,isIndexUser);
        this.healthWorkerId = healthWorkerId;
        this.healthWorkerUserName = healthWorkerUserName;
		
	}
	public GetApplicantByFilterResponse(Long id, String userName2, String roleType2, String userType2, Profile profile2,
			LocationDetails locationDetails2, Object object, int size, CommunicationDetails communicationDetails2,
			Date lastModifiedDate, String socialUID, String string, Long healthWorkerId2, String string2,
			Object object2, Long indexUserId2, boolean indexUser) {
		// TODO Auto-generated constructor stub
	}



    
}
